package dev.bettermace.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.bettermace.BetterMace;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Конфиг мода. Хранится в config/bettermace.json и читается при старте мода.
 */
public class BetterMaceConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static BetterMaceConfig INSTANCE = new BetterMaceConfig();

	// === AOE smash attack ===
	/** Включает удар по площади при смэш-атаке булавы. */
	public boolean aoeEnabled = true;
	/** Базовый радиус AOE (в блоках). */
	public double aoeRadius = 2.5;
	/** Дополнительный радиус за каждый блок падения. */
	public double aoeRadiusPerFallBlock = 0.15;
	/** Максимальная прибавка к радиусу от падения. */
	public double aoeRadiusMax = 3.5;
	/** Вертикальная половина-высота AOE box. */
	public double aoeRadiusVertical = 1.5;
	/** Множитель урона по соседним целям относительно бонуса от падения. */
	public float aoeDamageMultiplier = 0.6f;
	/** Сила отбрасывания соседних целей наружу. */
	public double aoeKnockbackStrength = 0.45;
	/** Минимальное расстояние падения для активации AOE. */
	public float aoeMinFallDistance = 1.5f;
	/** Не атаковать союзников/тех-же-команда сущностей. */
	public boolean ignoreTeammates = true;

	// === Optional lightning on extreme fall ===
	/** Призывать молнию при особо высоком падении. */
	public boolean lightningOnCriticalFall = false;
	/** Минимальное расстояние падения (блоков) для молнии. */
	public float lightningFallDistance = 12.0f;
	/** Молния наносит урон/поджигает (false = только визуал). */
	public boolean lightningDamages = false;

	// === Wind burst boost ===
	/** Дополнительный вертикальный импульс игроку при удачном смэше (бонус к Wind Burst). */
	public double smashSelfBounce = 0.0;

	public static BetterMaceConfig get() {
		return INSTANCE;
	}

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve("bettermace.json");
		try {
			if (Files.exists(path)) {
				String json = Files.readString(path);
				BetterMaceConfig loaded = GSON.fromJson(json, BetterMaceConfig.class);
				if (loaded != null) {
					INSTANCE = loaded;
				}
			} else {
				save();
			}
		} catch (IOException | RuntimeException e) {
			BetterMace.LOGGER.error("[BetterMace] failed to load config, using defaults", e);
			INSTANCE = new BetterMaceConfig();
		}
	}

	public static void save() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve("bettermace.json");
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(INSTANCE));
		} catch (IOException e) {
			BetterMace.LOGGER.error("[BetterMace] failed to save config", e);
		}
	}
}
