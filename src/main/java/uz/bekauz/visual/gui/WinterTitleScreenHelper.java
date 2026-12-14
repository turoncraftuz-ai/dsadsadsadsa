package uz.bekauz.visual.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import uz.bekauz.visual.config.ConfigManager;

/**
 * Asosiy Menyu (TitleScreen) ni Qishki uslubga va berilgan tugmalar tartibiga moslaydi:
 * 1) Yolg'iz o'yin
 * 2) Tarmoqli o'yin
 * 3) Qishki GUI • Kosmetika
 * 4) Sozlamalar (chap) | Chiqish (o'ng)
 */
public final class WinterTitleScreenHelper {
    private static final Identifier WINTER_BG = Identifier.of("bekauzvisual", "textures/gui/winter_bg.png");
    private static final SnowfallRenderer SNOWFALL = new SnowfallRenderer();

    private WinterTitleScreenHelper() {}

    public static void buildWinterButtons(Screen screen, java.util.function.Consumer<WinterButtonWidget> addBtn) {
        MinecraftClient client = MinecraftClient.getInstance();
        int centerX = screen.width / 2;
        int startY = screen.height / 2 - 24;
        int fullW = 220;
        int halfW = 106;
        int btnH = 22;
        int gap = 26;

        // 1. Yolg'iz o'yin
        addBtn.accept(new WinterButtonWidget(
                centerX - fullW / 2, startY, fullW, btnH,
                Text.literal("Yolg'iz o'yin"),
                btn -> client.setScreen(new SelectWorldScreen(screen))
        ));

        // 2. Tarmoqli o'yin
        addBtn.accept(new WinterButtonWidget(
                centerX - fullW / 2, startY + gap, fullW, btnH,
                Text.literal("Tarmoqli o'yin"),
                btn -> client.setScreen(new MultiplayerScreen(screen))
        ));

        // 3. Qishki GUI • Kosmetika
        addBtn.accept(new WinterButtonWidget(
                centerX - fullW / 2, startY + gap * 2, fullW, btnH,
                Text.literal("Qishki GUI • Kosmetika"),
                btn -> client.setScreen(new ClickGuiScreen(screen, "COSMETICS"))
        ));

        // 4. Sozlamalar va Chiqish (yonma-yon)
        addBtn.accept(new WinterButtonWidget(
                centerX - fullW / 2, startY + gap * 3 + 4, halfW, btnH,
                Text.literal("Sozlamalar"),
                btn -> client.setScreen(new ClickGuiScreen(screen, "ALL"))
        ));

        addBtn.accept(new WinterButtonWidget(
                centerX + 4, startY + gap * 3 + 4, halfW, btnH,
                Text.literal("Chiqish"),
                btn -> client.scheduleStop()
        ));

        // Minecraft standart sozlamalari uchun kichik qo'shimcha tugma (burchakda)
        addBtn.accept(new WinterButtonWidget(
                screen.width - 124, screen.height - 28, 112, 20,
                Text.literal("MC Sozlamalar"),
                btn -> client.setScreen(new OptionsScreen(screen, client.options))
        ));
    }

    public static void renderWinterBackground(DrawContext context, Screen screen, float delta) {
        context.drawTexture(
                RenderLayer::getGuiTextured,
                WINTER_BG,
                0, 0,
                0.0F, 0.0F,
                screen.width, screen.height,
                screen.width, screen.height
        );

        // Engil qishki qoramtir qatlam — tugmalar aniq o'qilishi uchun
        context.fillGradient(0, 0, screen.width, screen.height, 0x3304101E, 0x8804101E);
        WinterTheme.drawAuroraHeader(context, screen.width, screen.height, System.currentTimeMillis());

        if (ConfigManager.get().menuSnowfallEnabled) {
            SNOWFALL.render(context, screen.width, screen.height, delta);
        }

        // Tepada muzli BEKAUZ VISUAL sarlavhasi (fon rasmida ham logotip bor, qo'shimcha ramka sifatida)
        MinecraftClient client = MinecraftClient.getInstance();
        String subtitle = "Qishki Client Mod  •  Fabric 1.21.4";
        context.drawCenteredTextWithShadow(client.textRenderer, subtitle, screen.width / 2, screen.height / 2 - 44, 0xFFBAE6FD);
    }
}
