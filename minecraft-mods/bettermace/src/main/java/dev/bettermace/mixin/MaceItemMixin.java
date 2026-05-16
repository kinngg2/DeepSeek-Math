package dev.bettermace.mixin;

import dev.bettermace.config.BetterMaceConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(MaceItem.class)
public class MaceItemMixin {

	@Inject(method = "postHurtEnemy", at = @At("HEAD"))
	private void bettermace$applySmashExtras(ItemStack stack, LivingEntity target, LivingEntity attacker, CallbackInfoReturnable<Boolean> cir) {
		if (!(attacker instanceof PlayerEntity player)) {
			return;
		}
		if (!(player.getWorld() instanceof ServerWorld serverWorld)) {
			return;
		}

		BetterMaceConfig cfg = BetterMaceConfig.get();
		float fallDistance = player.fallDistance;
		if (fallDistance <= cfg.aoeMinFallDistance) {
			return;
		}
		if (player.isFallFlying()) {
			return;
		}

		float bonus = bettermace$computeBonusDamage(fallDistance);

		if (cfg.aoeEnabled) {
			double radius = cfg.aoeRadius + Math.min(fallDistance * cfg.aoeRadiusPerFallBlock, cfg.aoeRadiusMax);
			Box box = target.getBoundingBox().expand(radius, cfg.aoeRadiusVertical, radius);
			List<LivingEntity> nearby = serverWorld.getEntitiesByClass(LivingEntity.class, box,
				e -> e != attacker && e != target && e.isAlive() && !e.isSpectator()
					&& (!cfg.ignoreTeammates || !e.isTeammate(attacker)));

			float aoeDamage = bonus * cfg.aoeDamageMultiplier;
			if (aoeDamage > 0.0f) {
				Vec3d origin = target.getPos();
				for (LivingEntity entity : nearby) {
					entity.damage(serverWorld, serverWorld.getDamageSources().mobAttack(attacker), aoeDamage);
					Vec3d push = entity.getPos().subtract(origin);
					double len = push.length();
					if (len > 1.0E-4) {
						Vec3d outward = push.multiply(1.0 / len);
						entity.addVelocity(outward.x * cfg.aoeKnockbackStrength, 0.3, outward.z * cfg.aoeKnockbackStrength);
						entity.velocityModified = true;
					}
				}

				serverWorld.spawnParticles(ParticleTypes.SWEEP_ATTACK,
					target.getX(), target.getBodyY(0.5), target.getZ(),
					6, radius * 0.5, 0.1, radius * 0.5, 0.0);
				serverWorld.playSound(null, target.getX(), target.getY(), target.getZ(),
					SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundCategory.PLAYERS, 0.8f, 0.9f);
			}
		}

		if (cfg.smashSelfBounce > 0.0) {
			player.addVelocity(0.0, cfg.smashSelfBounce, 0.0);
			player.velocityModified = true;
		}

		if (cfg.lightningOnCriticalFall && fallDistance >= cfg.lightningFallDistance) {
			LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(serverWorld, SpawnReason.TRIGGERED);
			if (bolt != null) {
				bolt.refreshPositionAfterTeleport(target.getX(), target.getY(), target.getZ());
				bolt.setCosmetic(!cfg.lightningDamages);
				if (attacker instanceof net.minecraft.server.network.ServerPlayerEntity sp) {
					bolt.setChanneler(sp);
				}
				serverWorld.spawnEntity(bolt);
			}
		}
	}

	/**
	 * Имитирует ванильную формулу бонуса урона от падения для смэш-атаки булавы:
	 * 4 урона/блок за первые 3 блока, 2 урона/блок за следующие 5, 1 урона/блок далее.
	 */
	@Unique
	private static float bettermace$computeBonusDamage(float fallDistance) {
		float remaining = fallDistance;
		float dmg = 0.0f;
		float first = Math.min(remaining, 3.0f);
		dmg += first * 4.0f;
		remaining -= first;
		if (remaining <= 0.0f) {
			return dmg;
		}
		float second = Math.min(remaining, 5.0f);
		dmg += second * 2.0f;
		remaining -= second;
		if (remaining <= 0.0f) {
			return dmg;
		}
		dmg += remaining * 1.0f;
		return dmg;
	}
}
