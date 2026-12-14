package uz.bekauz.visual.cosmetics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uz.bekauz.visual.config.ConfigManager;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Resource pack formatida ulash mumkin bo'lgan 2D kosmetika atlas va elementlar reyestri.
 * assets/bekauzvisual/cosmetics/winter_cosmetics.json faylidan yuklaydi.
 */
public final class CosmeticRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger("BekauzVisual");
    private static final Identifier MANIFEST_ID = Identifier.of("bekauzvisual", "cosmetics/winter_cosmetics.json");

    private static Identifier atlasTexture = Identifier.of("bekauzvisual", "textures/cosmetics/winter_atlas.png");
    private static int atlasWidth = 1633;
    private static int atlasHeight = 1997;
    private static final List<CosmeticItem> ITEMS = new ArrayList<>();

    private CosmeticRegistry() {}

    public static void reloadFromResources() {
        ITEMS.clear();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getResourceManager() != null) {
            Optional<Resource> resourceOpt = client.getResourceManager().getResource(MANIFEST_ID);
            if (resourceOpt.isPresent()) {
                try (InputStreamReader reader = new InputStreamReader(resourceOpt.get().getInputStream(), StandardCharsets.UTF_8)) {
                    JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                    if (root.has("atlasTexture")) {
                        atlasTexture = Identifier.of(root.get("atlasTexture").getAsString());
                    }
                    if (root.has("atlasWidth")) {
                        atlasWidth = root.get("atlasWidth").getAsInt();
                    }
                    if (root.has("atlasHeight")) {
                        atlasHeight = root.get("atlasHeight").getAsInt();
                    }
                    JsonArray arr = root.getAsJsonArray("items");
                    for (JsonElement el : arr) {
                        JsonObject obj = el.getAsJsonObject();
                        ITEMS.add(new CosmeticItem(
                                obj.get("id").getAsString(),
                                obj.get("name").getAsString(),
                                CosmeticCategory.valueOf(obj.get("category").getAsString()),
                                obj.get("u").getAsInt(),
                                obj.get("v").getAsInt(),
                                obj.get("width").getAsInt(),
                                obj.get("height").getAsInt(),
                                obj.get("offsetY").getAsFloat(),
                                obj.get("scale").getAsFloat()
                        ));
                    }
                    return;
                } catch (Exception e) {
                    LOGGER.warn("winter_cosmetics.json o'qishda xatolik, zaxira ro'yxat yuklandi.", e);
                }
            }
        }
        loadFallbackDefaults();
    }

    private static void loadFallbackDefaults() {
        ITEMS.add(new CosmeticItem("hat_santa", "Qorbobo Shapkasi", CosmeticCategory.HATS, 620, 40, 400, 520, 0.48f, 0.62f));
        ITEMS.add(new CosmeticItem("hat_snowman", "Qorbola Shlyapasi", CosmeticCategory.HATS, 1080, 40, 450, 520, 0.50f, 0.62f));
        ITEMS.add(new CosmeticItem("hat_reindeer", "Shimol Bug'usi Shoxlari", CosmeticCategory.HATS, 560, 610, 530, 560, 0.52f, 0.68f));
        ITEMS.add(new CosmeticItem("hat_polar_beanie", "Oq Ayiq Shapka", CosmeticCategory.HATS, 1100, 620, 430, 550, 0.48f, 0.62f));
        ITEMS.add(new CosmeticItem("hat_tree", "Archa Shapkasi", CosmeticCategory.HATS, 610, 1200, 440, 420, 0.50f, 0.60f));
        ITEMS.add(new CosmeticItem("glasses_frost_visor", "Muzli Ko'zoynak", CosmeticCategory.GLASSES, 130, 610, 390, 560, 0.14f, 0.46f));
        ITEMS.add(new CosmeticItem("glasses_aurora_shades", "Aurora Ko'zoynak", CosmeticCategory.GLASSES, 80, 1240, 460, 380, 0.14f, 0.46f));
        ITEMS.add(new CosmeticItem("shoulder_scarf", "Qishki Sharf", CosmeticCategory.SHOULDER, 1090, 1280, 460, 340, 0.05f, 0.56f));
        ITEMS.add(new CosmeticItem("shoulder_gift_bag", "Bayram Xaltasi", CosmeticCategory.SHOULDER, 110, 30, 450, 520, 0.18f, 0.48f));
        ITEMS.add(new CosmeticItem("trail_aurora_ribbon", "Bayram Hassasi Iz", CosmeticCategory.TRAILS, 480, 1580, 260, 360, 0.0f, 0.45f));
        ITEMS.add(new CosmeticItem("particles_snowflakes", "Qor Uchqunlari", CosmeticCategory.SNOW_PARTICLES, 90, 1680, 260, 260, 0.0f, 0.45f));
    }

    public static Identifier getAtlasTexture() {
        return atlasTexture;
    }

    public static int getAtlasWidth() {
        return atlasWidth;
    }

    public static int getAtlasHeight() {
        return atlasHeight;
    }

    public static List<CosmeticItem> getAll() {
        if (ITEMS.isEmpty()) {
            reloadFromResources();
        }
        return ITEMS;
    }

    public static List<CosmeticItem> getByCategory(CosmeticCategory category) {
        return getAll().stream().filter(i -> i.category() == category).toList();
    }

    public static boolean isEquipped(String id) {
        return ConfigManager.get().equippedCosmetics.contains(id);
    }

    public static void toggleEquipped(String id) {
        List<String> list = ConfigManager.get().equippedCosmetics;
        if (list.contains(id)) {
            list.remove(id);
        } else {
            list.add(id);
        }
        ConfigManager.save();
    }
}
