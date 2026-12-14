package uz.bekauz.visual.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import uz.bekauz.visual.config.ConfigManager;
import uz.bekauz.visual.cosmetics.CosmeticCategory;
import uz.bekauz.visual.cosmetics.CosmeticItem;
import uz.bekauz.visual.cosmetics.CosmeticRegistry;

import java.util.List;

/**
 * Qishki GUI • Kosmetika ekrani.
 * 2D tekstura/atlas asosidagi shapkalar, ko'zoynak, yelka aksessuarlari, iz va qor effektlari.
 */
public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private final SnowfallRenderer snowfall = new SnowfallRenderer();
    private CosmeticCategory selectedCategory = CosmeticCategory.HATS;

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("Qishki GUI • Kosmetika"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int leftX = 24;
        int topY = 54;

        // Kategoriya tugmalari
        CosmeticCategory[] categories = CosmeticCategory.values();
        int tabX = leftX;
        for (CosmeticCategory cat : categories) {
            int w = 122;
            this.addDrawableChild(new WinterButtonWidget(
                    tabX, topY, w, 22,
                    Text.literal((cat == selectedCategory ? "▶ " : "") + cat.getTitleUz()),
                    btn -> {
                        selectedCategory = cat;
                        this.init();
                    }
            ));
            tabX += w + 6;
        }

        // Kosmetikani umumiy yoqish/o'chirish tugmasi
        this.addDrawableChild(new WinterButtonWidget(
                this.width - 178, 18, 154, 22,
                Text.literal("Kosmetika: " + (ConfigManager.get().cosmeticsEnabled ? "YONIQ" : "O'CHIQ")),
                btn -> {
                    ConfigManager.get().cosmeticsEnabled = !ConfigManager.get().cosmeticsEnabled;
                    ConfigManager.save();
                    this.init();
                }
        ));

        // Tanlangan kategoriyadagi 2D atlas elementlari
        List<CosmeticItem> items = CosmeticRegistry.getByCategory(selectedCategory);
        int cardY = 92;
        for (CosmeticItem item : items) {
            boolean equipped = CosmeticRegistry.isEquipped(item.id());
            this.addDrawableChild(new WinterButtonWidget(
                    leftX + 190, cardY + 12, 136, 22,
                    Text.literal(equipped ? "✓ Tanlangan" : "Yoqish"),
                    btn -> {
                        CosmeticRegistry.toggleEquipped(item.id());
                        this.init();
                    }
            ));
            cardY += 54;
        }

        // Ortga tugmasi
        this.addDrawableChild(new WinterButtonWidget(
                24, this.height - 36, 120, 22,
                Text.literal("← Ortga"),
                btn -> this.close()
        ));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, this.width, this.height, 0xFF071426, 0xFF0C2440);
        WinterTheme.drawAuroraHeader(context, this.width, this.height, System.currentTimeMillis());
        snowfall.render(context, this.width, this.height, delta);

        // Sarlavha
        context.drawTextWithShadow(this.textRenderer, "Qishki GUI • 2D Kosmetika (Resource Pack Atlas)", 24, 22, 0xFFE0F7FF);

        // Element kartochkalari (2D atlasdan sprite chizish)
        List<CosmeticItem> items = CosmeticRegistry.getByCategory(selectedCategory);
        int cardY = 92;
        for (CosmeticItem item : items) {
            boolean equipped = CosmeticRegistry.isEquipped(item.id());
            WinterTheme.drawFrostBox(
                    context, 24, cardY, 316, 46,
                    equipped ? 0xCC12385E : WinterTheme.ICE_BG,
                    equipped ? WinterTheme.AURORA_CYAN : WinterTheme.ICE_BORDER
            );

            // 2D Atlas ikonka preview (3D model emas!)
            context.drawTexture(
                    RenderLayer::getGuiTextured,
                    CosmeticRegistry.getAtlasTexture(),
                    32, cardY + 7,
                    (float) item.u(), (float) item.v(),
                    32, 32,
                    item.width(), item.height(),
                    CosmeticRegistry.getAtlasWidth(),
                    CosmeticRegistry.getAtlasHeight()
            );

            context.drawTextWithShadow(this.textRenderer, item.name(), 72, cardY + 12, 0xFFFFFFFF);
            context.drawTextWithShadow(
                    this.textRenderer,
                    equipped ? "Faol • 2D Atlas" : "2D Tekstura",
                    72, cardY + 25,
                    equipped ? 0xFF5EEAD4 : 0xFF93C5FD
            );
            cardY += 54;
        }

        // O'ng tarafdagi 2D ko'rinish ramkasi
        int previewX = 364;
        int previewW = Math.max(180, this.width - previewX - 24);
        WinterTheme.drawFrostBox(context, previewX, 92, previewW, Math.max(180, this.height - 144), WinterTheme.ICE_BG, WinterTheme.ICE_BORDER);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "Faol 2D Kosmetikalar: " + ConfigManager.get().equippedCosmetics.size(),
                previewX + previewW / 2, 108,
                0xFFE0F7FF
        );

        int py = 132;
        for (CosmeticItem item : CosmeticRegistry.getAll()) {
            if (CosmeticRegistry.isEquipped(item.id())) {
                context.drawTextWithShadow(this.textRenderer, "❄ " + item.name(), previewX + 18, py, 0xFF5EEAD4);
                py += 16;
            }
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
