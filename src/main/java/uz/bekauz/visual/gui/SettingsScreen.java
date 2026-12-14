package uz.bekauz.visual.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import uz.bekauz.visual.config.BekauzConfig;
import uz.bekauz.visual.config.ConfigManager;

/**
 * BEKAUZ VISUAL Sozlamalar ekrani:
 * Modullarni yoqish/o'chirish, hotbar joyi, qishki ranglar, nishon va HUD pozitsiyasi muharriri.
 */
public class SettingsScreen extends Screen {
    private final Screen parent;
    private final SnowfallRenderer snowfall = new SnowfallRenderer();

    public SettingsScreen(Screen parent) {
        super(Text.literal("BEKAUZ VISUAL • Sozlamalar"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        BekauzConfig cfg = ConfigManager.get();
        int col1 = 28;
        int col2 = Math.max(250, this.width / 2 + 12);
        int y = 56;
        int btnW = 205;

        this.addDrawableChild(new WinterButtonWidget(col1, y, btnW, 22,
                Text.literal("HUD Moduli: " + onOff(cfg.hudEnabled)),
                b -> { cfg.hudEnabled = !cfg.hudEnabled; ConfigManager.save(); init(); }));

        this.addDrawableChild(new WinterButtonWidget(col1, y + 28, btnW, 22,
                Text.literal("Hotbar: " + (cfg.hotbarAtTop ? "TEPADA" : "PASTDA")),
                b -> { cfg.hotbarAtTop = !cfg.hotbarAtTop; ConfigManager.save(); init(); }));

        this.addDrawableChild(new WinterButtonWidget(col1, y + 56, btnW, 22,
                Text.literal("Server IP/Nom: " + onOff(cfg.showServerInfo)),
                b -> { cfg.showServerInfo = !cfg.showServerInfo; ConfigManager.save(); init(); }));

        this.addDrawableChild(new WinterButtonWidget(col1, y + 84, btnW, 22,
                Text.literal("Nickname: " + onOff(cfg.showNickname)),
                b -> { cfg.showNickname = !cfg.showNickname; ConfigManager.save(); init(); }));

        this.addDrawableChild(new WinterButtonWidget(col1, y + 112, btnW, 22,
                Text.literal("FPS: " + onOff(cfg.showFps) + " | Ping: " + onOff(cfg.showPing)),
                b -> { cfg.showFps = !cfg.showFps; cfg.showPing = cfg.showFps; ConfigManager.save(); init(); }));

        this.addDrawableChild(new WinterButtonWidget(col1, y + 140, btnW, 22,
                Text.literal("CPS Ko'rsatkichi: " + onOff(cfg.showCps)),
                b -> { cfg.showCps = !cfg.showCps; ConfigManager.save(); init(); }));

        // O'ng ustun: PvP, Nishon va HUD joylashuvi
        this.addDrawableChild(new WinterButtonWidget(col2, y, btnW, 22,
                Text.literal("PvP Tugmalari: " + onOff(cfg.showPvpButtons)),
                b -> { cfg.showPvpButtons = !cfg.showPvpButtons; ConfigManager.save(); init(); }));

        this.addDrawableChild(new WinterButtonWidget(col2, y + 28, btnW, 22,
                Text.literal("3 Tezkor Slot: " + onOff(cfg.showQuickSlots)),
                b -> { cfg.showQuickSlots = !cfg.showQuickSlots; ConfigManager.save(); init(); }));

        this.addDrawableChild(new WinterButtonWidget(col2, y + 56, btnW, 22,
                Text.literal("Qishki Nishon: " + (cfg.customCrosshairEnabled ? cfg.crosshairShape : "O'CHIQ")),
                b -> {
                    if (!cfg.customCrosshairEnabled) {
                        cfg.customCrosshairEnabled = true;
                        cfg.crosshairShape = "SNOWFLAKE";
                    } else {
                        cfg.crosshairShape = switch (cfg.crosshairShape) {
                            case "SNOWFLAKE" -> "STAR";
                            case "STAR" -> "DOT";
                            case "DOT" -> "PLUS";
                            default -> { cfg.customCrosshairEnabled = false; yield "SNOWFLAKE"; }
                        };
                    }
                    ConfigManager.save();
                    init();
                }));

        this.addDrawableChild(new WinterButtonWidget(col2, y + 84, btnW, 22,
                Text.literal("Nishon o'lchami: " + cfg.crosshairSize + "px"),
                b -> { cfg.crosshairSize = cfg.crosshairSize >= 12 ? 4 : cfg.crosshairSize + 2; ConfigManager.save(); init(); }));

        this.addDrawableChild(new WinterButtonWidget(col2, y + 112, btnW, 22,
                Text.literal("Qishki Rangni Almashtirish"),
                b -> {
                    if (cfg.accentColor == 0xFF5EEAD4) {
                        cfg.accentColor = 0xFF7DD3FC;
                        cfg.crosshairColor = 0xFF7DD3FC;
                    } else if (cfg.accentColor == 0xFF7DD3FC) {
                        cfg.accentColor = 0xFFFFFFFF;
                        cfg.crosshairColor = 0xFFFFFFFF;
                    } else {
                        cfg.accentColor = 0xFF5EEAD4;
                        cfg.crosshairColor = 0xFF5EEAD4;
                    }
                    ConfigManager.save();
                    init();
                }));

        this.addDrawableChild(new WinterButtonWidget(col2, y + 140, btnW, 22,
                Text.literal("HUD Pozitsiyasini Surish"),
                b -> {
                    if (this.client != null) {
                        this.client.setScreen(new HudEditorScreen(this));
                    }
                }));

        this.addDrawableChild(new WinterButtonWidget(28, this.height - 36, 130, 22,
                Text.literal("← Saqlab chiqish"),
                b -> close()));
    }

    private String onOff(boolean v) {
        return v ? "YONIQ" : "O'CHIQ";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, this.width, this.height, 0xFF071426, 0xFF0C2440);
        WinterTheme.drawAuroraHeader(context, this.width, this.height, System.currentTimeMillis());
        snowfall.render(context, this.width, this.height, delta);

        context.drawTextWithShadow(this.textRenderer, "BEKAUZ VISUAL • Sozlamalar (config/bekauz_visual.json)", 28, 22, 0xFFE0F7FF);
        context.drawTextWithShadow(this.textRenderer, "Eslatma: Tugma biriktirishlari (R, V, G, K) Minecraft Sozlamalar -> Controls da o'zgartiriladi.", 28, this.height - 56, 0xFF93C5FD);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ConfigManager.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
