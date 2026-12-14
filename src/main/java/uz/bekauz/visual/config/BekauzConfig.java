package uz.bekauz.visual.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BEKAUZ VISUAL modining barcha client-side sozlamalari modeli.
 * config/bekauz_visual.json fayliga saqlanadi va yuklanadi.
 */
public class BekauzConfig {

    // Umumiy qishki UI va zarracha sozlamalari
    public boolean winterTitleEnabled = true;
    public boolean menuSnowfallEnabled = true;
    public boolean cosmeticsEnabled = true;

    // HUD modullarini yoqish/o'chirish
    public boolean hudEnabled = true;
    public boolean showServerInfo = true;
    public boolean showNickname = true;
    public boolean showFps = true;
    public boolean showPing = true;
    public boolean showCps = true;
    public boolean showPvpButtons = true;
    public boolean showQuickSlots = true;
    public boolean showInventoryBadge = true;

    // Hotbar joylashuvi: true = ekranning TEPASIDA, false = standart PASTDA
    public boolean hotbarAtTop = true;

    // Qishki ranglar (ARGB int formatida)
    public int accentColor = 0xFF5EEAD4;      // Aurora och havorang
    public int frameBgColor = 0xCC0A1D35;     // Muzli ko'k yarim shaffof fon
    public int frameBorderColor = 0xFF7DD3FC; // Muzli ramka chizig'i

    // 3 ta qo'shimcha tezkor slot uchun buyum ID lari (faqat qo'lga almashtirish)
    public List<String> quickSlotItems = new ArrayList<>(List.of(
            "minecraft:totem_of_undying",
            "minecraft:golden_apple",
            "minecraft:ender_pearl"
    ));

    // Custom Qishki Nishon (Crosshair) sozlamalari — faqat vizual, aim-assist yo'q
    public boolean customCrosshairEnabled = true;
    public String crosshairShape = "SNOWFLAKE"; // SNOWFLAKE, STAR, DOT, PLUS
    public int crosshairColor = 0xFF7DD3FC;
    public int crosshairSize = 7;
    public int crosshairThickness = 2;

    // Tanlangan 2D kosmetikalar ID ro'yxati
    public List<String> equippedCosmetics = new ArrayList<>(List.of(
            "hat_santa",
            "particles_snowflakes"
    ));

    // ClickGUI sevimli modullar ro'yxati
    public List<String> favoriteModules = new ArrayList<>(List.of(
            "TopHotbar",
            "WinterCrosshair"
    ));

    // Ekranda surib o'zgartiriladigan HUD elementlari pozitsiyalari (normalized 0.0 - 1.0 yoki piksel)
    public Map<String, HudPos> hudPositions = createDefaultHudPositions();

    private static Map<String, HudPos> createDefaultHudPositions() {
        Map<String, HudPos> map = new HashMap<>();
        map.put("serverInfo", new HudPos(12, 12));
        map.put("nickname", new HudPos(12, 42));
        map.put("metrics", new HudPos(12, 72));
        map.put("pvpPanel", new HudPos(12, 118));
        map.put("inventoryBadge", new HudPos(12, 168));
        return map;
    }

    /**
     * HUD elementining X va Y piksel koordinatalari.
     */
    public static class HudPos {
        public int x;
        public int y;

        public HudPos() {}

        public HudPos(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
