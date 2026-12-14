package uz.bekauz.visual.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import uz.bekauz.visual.config.BekauzConfig;
import uz.bekauz.visual.config.ConfigManager;
import uz.bekauz.visual.cosmetics.CosmeticItem;
import uz.bekauz.visual.cosmetics.CosmeticRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Zamonaviy yon-panelli va 3 ustunli ClickGUI ekrani (Neptune uslubida, qishki ranglarda).
 * Chap panel: Client categories (All, HUD, PvP, Kosmetika, Visuals) va Settings (Themes, Favorites).
 * Yuqori qism: Qidiruv maydoni, ping va HUD surish tugmasi.
 */
public class ClickGuiScreen extends Screen {
    private final Screen parent;
    private final SnowfallRenderer snowfall = new SnowfallRenderer();

    private String selectedCategory = "ALL";
    private TextFieldWidget searchField;
    private String searchQuery = "";
    private int panelX, panelY, panelW, panelH;
    private final List<WinterButtonWidget> moduleButtons = new ArrayList<>();

    public ClickGuiScreen(Screen parent, String initialCategory) {
        super(Text.literal("BEKAUZ VISUAL • ClickGUI"));
        this.parent = parent;
        if (initialCategory != null) {
            this.selectedCategory = initialCategory;
        }
    }

    @Override
    protected void init() {
        this.clearChildren();
        panelW = Math.min(760, this.width - 36);
        panelH = Math.min(440, this.height - 36);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        // Chap yon panel tugmalari
        int sideW = 138;
        int sx = panelX + 10;
        int sy = panelY + 46;

        String[][] cats = {
                {"ALL", "All"},
                {"HUD", "HUD"},
                {"PVP", "PvP"},
                {"COSMETICS", "Kosmetika"},
                {"VISUALS", "Visuals"},
                {"FAVORITES", "Favorites"},
                {"SETTINGS", "Settings"}
        };

        for (String[] cat : cats) {
            String catId = cat[0];
            String label = (catId.equals(selectedCategory) ? "▶ " : "") + cat[1];
            this.addDrawableChild(new WinterButtonWidget(sx, sy, sideW - 20, 20, Text.literal(label), b -> {
                selectedCategory = catId;
                this.init();
            }));
            sy += 24;
        }

        // Ortga / Yopish tugmasi
        this.addDrawableChild(new WinterButtonWidget(sx, panelY + panelH - 30, sideW - 20, 20,
                Text.literal("← Yopish"), b -> this.close()));

        // Yuqori qidiruv maydoni
        int contentX = panelX + sideW + 12;
        searchField = new TextFieldWidget(this.textRenderer, contentX + 90, panelY + 10, 180, 18, Text.literal("Search"));
        searchField.setText(searchQuery);
        searchField.setPlaceholder(Text.literal("Search..."));
        searchField.setChangedListener(q -> {
            this.searchQuery = q;
            rebuildModuleToggles();
        });
        this.addDrawableChild(searchField);

        // HUD Surish tugmasi yuqori o'ng burchakda
        this.addDrawableChild(new WinterButtonWidget(panelX + panelW - 118, panelY + 9, 108, 20,
                Text.literal("HUD Surish"), b -> {
            if (this.client != null) {
                this.client.setScreen(new HudEditorScreen(this));
            }
        }));

        rebuildModuleToggles();
    }

    private void rebuildModuleToggles() {
        for (WinterButtonWidget oldBtn : moduleButtons) {
            this.remove(oldBtn);
        }
        moduleButtons.clear();

        List<ModuleEntry> entries = collectModules();
        int sideW = 138;
        int contentX = panelX + sideW + 12;
        int contentW = panelW - sideW - 24;
        int cols = contentW >= 540 ? 3 : 2;
        int gap = 8;
        int cardW = (contentW - gap * (cols - 1)) / cols;
        int cardH = 30;
        int startY = panelY + 46;

        // Modul toggle tugmalari
        for (int i = 0; i < entries.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int cx = contentX + col * (cardW + gap);
            int cy = startY + row * (cardH + gap);
            if (cy + cardH > panelY + panelH - 12) {
                break;
            }
            ModuleEntry entry = entries.get(i);
            boolean active = entry.enabled.getAsBoolean();
            WinterButtonWidget btn = new WinterButtonWidget(
                    cx + cardW - 44, cy + 5, 38, 20,
                    Text.literal(active ? "ON" : "OFF"),
                    b -> {
                        entry.onToggle.run();
                        ConfigManager.save();
                        this.init();
                    }
            );
            moduleButtons.add(btn);
            this.addDrawableChild(btn);
        }
    }

    private List<ModuleEntry> collectModules() {
        BekauzConfig cfg = ConfigManager.get();
        List<ModuleEntry> all = new ArrayList<>();

        all.add(new ModuleEntry("TopHotbar", "HUD", () -> cfg.hotbarAtTop, () -> cfg.hotbarAtTop = !cfg.hotbarAtTop));
        all.add(new ModuleEntry("ServerInfo", "HUD", () -> cfg.showServerInfo, () -> cfg.showServerInfo = !cfg.showServerInfo));
        all.add(new ModuleEntry("PlayerNick", "HUD", () -> cfg.showNickname, () -> cfg.showNickname = !cfg.showNickname));
        all.add(new ModuleEntry("FpsDisplay", "HUD", () -> cfg.showFps, () -> cfg.showFps = !cfg.showFps));
        all.add(new ModuleEntry("PingDisplay", "HUD", () -> cfg.showPing, () -> cfg.showPing = !cfg.showPing));
        all.add(new ModuleEntry("CpsCounter", "HUD", () -> cfg.showCps, () -> cfg.showCps = !cfg.showCps));
        all.add(new ModuleEntry("InventoryHud", "HUD", () -> cfg.showInventoryBadge, () -> cfg.showInventoryBadge = !cfg.showInventoryBadge));

        all.add(new ModuleEntry("PvPButtons", "PVP", () -> cfg.showPvpButtons, () -> cfg.showPvpButtons = !cfg.showPvpButtons));
        all.add(new ModuleEntry("ExtraSlots", "PVP", () -> cfg.showQuickSlots, () -> cfg.showQuickSlots = !cfg.showQuickSlots));

        all.add(new ModuleEntry("WinterCrosshair", "VISUALS", () -> cfg.customCrosshairEnabled, () -> cfg.customCrosshairEnabled = !cfg.customCrosshairEnabled));
        all.add(new ModuleEntry("WinterHud", "VISUALS", () -> cfg.hudEnabled, () -> cfg.hudEnabled = !cfg.hudEnabled));
        all.add(new ModuleEntry("WinterTitle", "VISUALS", () -> cfg.winterTitleEnabled, () -> cfg.winterTitleEnabled = !cfg.winterTitleEnabled));
        all.add(new ModuleEntry("MenuSnowfall", "VISUALS", () -> cfg.menuSnowfallEnabled, () -> cfg.menuSnowfallEnabled = !cfg.menuSnowfallEnabled));
        all.add(new ModuleEntry("Cosmetics2D", "VISUALS", () -> cfg.cosmeticsEnabled, () -> cfg.cosmeticsEnabled = !cfg.cosmeticsEnabled));

        for (CosmeticItem item : CosmeticRegistry.getAll()) {
            all.add(new ModuleEntry(
                    item.name(),
                    "COSMETICS",
                    () -> CosmeticRegistry.isEquipped(item.id()),
                    () -> CosmeticRegistry.toggleEquipped(item.id())
            ));
        }

        String q = searchQuery == null ? "" : searchQuery.trim().toLowerCase();
        List<ModuleEntry> filtered = new ArrayList<>();
        for (ModuleEntry m : all) {
            if ("FAVORITES".equals(selectedCategory) && !cfg.favoriteModules.contains(m.name)) {
                continue;
            }
            if (!"ALL".equals(selectedCategory) && !"SETTINGS".equals(selectedCategory) && !"FAVORITES".equals(selectedCategory)) {
                if (!m.category.equals(selectedCategory)) {
                    continue;
                }
            }
            if (!q.isEmpty() && !m.name.toLowerCase().contains(q)) {
                continue;
            }
            filtered.add(m);
        }
        return filtered;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x99040A14);
        if (ConfigManager.get().menuSnowfallEnabled) {
            snowfall.render(context, this.width, this.height, delta);
        }

        int sideW = 138;
        // Asosiy ClickGUI oynasi
        WinterTheme.drawFrostBox(context, panelX, panelY, panelW, panelH, 0xEE0B1320, 0xFF334155);
        // Chap yon panel
        WinterTheme.drawFrostBox(context, panelX, panelY, sideW, panelH, 0xF5080E18, 0xFF1E293B);
        // Yuqori chiziq
        context.fill(panelX + sideW, panelY + 36, panelX + panelW, panelY + 37, 0xFF1E293B);

        // Brand va kategoriya sarlavhalari
        context.drawTextWithShadow(this.textRenderer, "BEKAUZ", panelX + 14, panelY + 14, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, selectedCategory, panelX + sideW + 14, panelY + 14, 0xFFE2E8F0);

        // Modul kartochkalari foni (3 ustunli panjara)
        List<ModuleEntry> entries = collectModules();
        int contentX = panelX + sideW + 12;
        int contentW = panelW - sideW - 24;
        int cols = contentW >= 540 ? 3 : 2;
        int gap = 8;
        int cardW = (contentW - gap * (cols - 1)) / cols;
        int cardH = 30;
        int startY = panelY + 46;

        for (int i = 0; i < entries.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int cx = contentX + col * (cardW + gap);
            int cy = startY + row * (cardH + gap);
            if (cy + cardH > panelY + panelH - 12) {
                break;
            }
            ModuleEntry entry = entries.get(i);
            boolean active = entry.enabled.getAsBoolean();
            WinterTheme.drawFrostBox(
                    context, cx, cy, cardW, cardH,
                    active ? 0xEE142338 : 0xEE0F1828,
                    active ? 0xFF5EEAD4 : 0xFF1E293B
            );
            context.drawTextWithShadow(this.textRenderer, entry.name, cx + 8, cy + 11, active ? 0xFFFFFFFF : 0xFFCBD5E1);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ConfigManager.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    private record ModuleEntry(String name, String category, BooleanSupplier enabled, Runnable onToggle) {}
}
