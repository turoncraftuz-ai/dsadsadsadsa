package uz.bekauz.visual.gui;

import net.minecraft.client.gui.DrawContext;

/**
 * Qishki uslubdagi muzli ramka, aurora fon va ranglar yordamchisi.
 */
public final class WinterTheme {

    public static final int ICE_BG = 0xCC0A1D35;
    public static final int ICE_BG_HOVER = 0xE6133660;
    public static final int ICE_BORDER = 0xFF7DD3FC;
    public static final int ICE_BORDER_GLOW = 0xFFE0F7FF;
    public static final int AURORA_CYAN = 0xFF5EEAD4;
    public static final int TEXT_WHITE = 0xFFF0F9FF;

    private WinterTheme() {}

    /**
     * Muzli ko'k fon va yaltiroq havorang ramkali quti chizadi.
     */
    public static void drawFrostBox(DrawContext context, int x, int y, int width, int height, int bgColor, int borderColor) {
        context.fill(x, y, x + width, y + height, bgColor);
        // Yuqori muz yorug'ligi
        context.fill(x, y, x + width, y + 1, borderColor);
        // Pastki soya chizig'i
        context.fill(x, y + height - 1, x + width, y + height, (borderColor & 0x00FFFFFF) | 0xAA000000);
        // Chap va o'ng qirralar
        context.fill(x, y, x + 1, y + height, borderColor);
        context.fill(x + width - 1, y, x + width, y + height, borderColor);
    }

    /**
     * Ekran tepasida shimol nuri (aurora) gradientini chizadi.
     */
    public static void drawAuroraHeader(DrawContext context, int width, int height, long timeMs) {
        float pulse = (float) (Math.sin(timeMs * 0.0015) * 0.5 + 0.5);
        int alpha = (int) (45 + pulse * 45);
        int topColor = (alpha << 24) | 0x002DD4BF;
        int bottomColor = 0x00051224;
        context.fillGradient(0, 0, width, height / 3, topColor, bottomColor);
    }
}
