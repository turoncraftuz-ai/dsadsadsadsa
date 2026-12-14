package uz.bekauz.visual.hud;

import net.minecraft.client.gui.DrawContext;
import uz.bekauz.visual.config.BekauzConfig;
import uz.bekauz.visual.config.ConfigManager;

/**
 * Qishki nishon (Crosshair) chizuvchisi.
 * Shakllar: SNOWFLAKE (qor parchasi), STAR (yulduz), DOT (nuqta), PLUS (plyus).
 * Qat'iyan faqat vizual — aimbot yoki aim-assist mavjud emas.
 */
public final class CrosshairRenderer {

    private CrosshairRenderer() {}

    public static void render(DrawContext context, int screenWidth, int screenHeight) {
        BekauzConfig cfg = ConfigManager.get();
        if (!cfg.customCrosshairEnabled) {
            return;
        }

        int cx = screenWidth / 2;
        int cy = screenHeight / 2;
        int size = Math.max(3, Math.min(16, cfg.crosshairSize));
        int t = Math.max(1, Math.min(4, cfg.crosshairThickness));
        int halfT = t / 2;
        int color = cfg.crosshairColor | 0xFF000000;

        switch (cfg.crosshairShape) {
            case "DOT" -> context.fill(cx - t, cy - t, cx + t + 1, cy + t + 1, color);
            case "STAR" -> {
                // Gorizontal va vertikal chiziqlar + diagonal nurlar
                context.fill(cx - size, cy - halfT, cx + size + 1, cy + halfT + 1, color);
                context.fill(cx - halfT, cy - size, cx + halfT + 1, cy + size + 1, color);
                int diag = Math.max(2, size * 2 / 3);
                for (int i = 2; i <= diag; i++) {
                    context.fill(cx - i, cy - i, cx - i + 1, cy - i + 1, color);
                    context.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, color);
                    context.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, color);
                    context.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, color);
                }
            }
            case "SNOWFLAKE" -> {
                // Qor parchasi: asosiy o'qlar + kristall uchlari
                context.fill(cx - size, cy - halfT, cx + size + 1, cy + halfT + 1, color);
                context.fill(cx - halfT, cy - size, cx + halfT + 1, cy + size + 1, color);
                int branch = Math.max(2, size / 2);
                context.fill(cx - branch, cy - branch, cx - branch + t, cy - branch + t, color);
                context.fill(cx + branch - t + 1, cy - branch, cx + branch + 1, cy - branch + t, color);
                context.fill(cx - branch, cy + branch - t + 1, cx - branch + t, cy + branch + 1, color);
                context.fill(cx + branch - t + 1, cy + branch - t + 1, cx + branch + 1, cy + branch + 1, color);
                // Markaziy oq muz nuqta
                context.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);
            }
            default -> {
                // PLUS: markazda bo'shliq bilan toza plyus
                int gap = 2;
                context.fill(cx - size, cy - halfT, cx - gap, cy + halfT + 1, color);
                context.fill(cx + gap + 1, cy - halfT, cx + size + 1, cy + halfT + 1, color);
                context.fill(cx - halfT, cy - size, cx + halfT + 1, cy - gap, color);
                context.fill(cx - halfT, cy + gap + 1, cx + halfT + 1, cy + size + 1, color);
            }
        }
    }
}
