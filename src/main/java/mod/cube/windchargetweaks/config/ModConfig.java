package mod.cube.windchargetweaks.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("WindCharge&PearlTweaks");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("WindCharge&PearlTweaks.json");

    private static volatile ModConfig instance = new ModConfig();

    public float PearlHitboxMultiplier = 1.5f;
    public float WindChargeHitboxMultiplier = 3.0f;
    public float WindChargeDivergence = 0.5f;
    public float PearlDivergence = 0.5f;

    public static ModConfig get() {
        return instance;
    }

    public static boolean load() {
        if (Files.notExists(PATH)) {
            ModConfig defaults = new ModConfig();
            instance = defaults;
            save(defaults);
            return true;
        }

        try {
            String json = Files.readString(PATH);
            ModConfig loaded = GSON.fromJson(json, ModConfig.class);
            if (loaded == null) {
                LOGGER.warn("Config file {} was empty; keeping active values", PATH);
                return false;
            }
            loaded.sanitize();
            instance = loaded;
            return true;
        } catch (IOException | JsonParseException e) {
            LOGGER.error("Failed to reload {}; keeping active values", PATH, e);
            return false;
        }
    }

    private void sanitize() {
        if (!Float.isFinite(PearlHitboxMultiplier) || PearlHitboxMultiplier <= 0.0) {
            PearlHitboxMultiplier = 1.5f;
        }
        if (!Float.isFinite(WindChargeDivergence) || WindChargeDivergence < 0.0) {
            WindChargeDivergence = 0.5f;
        }
        if (!Float.isFinite(WindChargeHitboxMultiplier) || WindChargeHitboxMultiplier <= 0.0) {
            WindChargeHitboxMultiplier = 3.0f;
        }
        if (!Float.isFinite(PearlDivergence) || PearlDivergence < 0.0f) {
            PearlDivergence = 0.5f;
        }
    }

    private static void save(ModConfig config) {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(config));
        } catch (IOException e) {
            LOGGER.error("Failed to write default config to {}", PATH, e);
        }
    }
}