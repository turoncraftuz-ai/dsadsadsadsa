package uz.bekauz.visual.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * ConfigManager sozlamalarni config/bekauz_visual.json faylidan o'qiydi va saqlaydi.
 */
public final class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("BekauzVisual");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("bekauz_visual.json");

    private static BekauzConfig config = new BekauzConfig();

    private ConfigManager() {}

    public static BekauzConfig get() {
        return config;
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            config = new BekauzConfig();
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            BekauzConfig loaded = GSON.fromJson(reader, BekauzConfig.class);
            if (loaded != null) {
                config = loaded;
                ensureDefaults();
            }
        } catch (Exception e) {
            LOGGER.warn("bekauz_visual.json o'qishda xatolik, standart sozlamalar tiklandi.", e);
            config = new BekauzConfig();
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            LOGGER.error("bekauz_visual.json saqlashda xatolik yuz berdi.", e);
        }
    }

    private static void ensureDefaults() {
        BekauzConfig defaults = new BekauzConfig();
        if (config.quickSlotItems == null || config.quickSlotItems.size() < 3) {
            config.quickSlotItems = defaults.quickSlotItems;
        }
        if (config.equippedCosmetics == null) {
            config.equippedCosmetics = defaults.equippedCosmetics;
        }
        if (config.hudPositions == null) {
            config.hudPositions = defaults.hudPositions;
        } else {
            defaults.hudPositions.forEach((k, v) -> config.hudPositions.putIfAbsent(k, v));
        }
    }
}
