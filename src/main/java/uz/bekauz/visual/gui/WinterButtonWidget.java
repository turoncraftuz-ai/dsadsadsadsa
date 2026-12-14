package uz.bekauz.visual.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Yumshoq hover animatsiyali, muzli/yorishuvchi qishki tugma komponenti.
 */
public class WinterButtonWidget extends ButtonWidget {
    private float hoverAnim = 0.0F;

    public WinterButtonWidget(int x, int y, int width, int height, Text message, PressAction onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION_SUPPLIER);
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        float target = this.isHovered() && this.active ? 1.0F : 0.0F;
        hoverAnim += (target - hoverAnim) * Math.min(1.0F, delta * 0.35F);

        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();

        int bg = blendColor(WinterTheme.ICE_BG, WinterTheme.ICE_BG_HOVER, hoverAnim);
        int border = blendColor(WinterTheme.ICE_BORDER, WinterTheme.ICE_BORDER_GLOW, hoverAnim);

        if (hoverAnim > 0.05F) {
            int glowAlpha = (int) (hoverAnim * 70.0F);
            context.fill(x - 2, y - 2, x + w + 2, y + h + 2, (glowAlpha << 24) | 0x007DD3FC);
        }

        WinterTheme.drawFrostBox(context, x, y, w, h, bg, border);

        // Ichki yuqori muz chizig'i
        context.fill(x + 2, y + 2, x + w - 2, y + 3, 0x44FFFFFF);

        int textColor = this.active ? (hoverAnim > 0.5F ? 0xFFFFFFFF : WinterTheme.TEXT_WHITE) : 0xFF7A8FA8;
        context.drawCenteredTextWithShadow(
                MinecraftClient.getInstance().textRenderer,
                this.getMessage(),
                x + w / 2,
                y + (h - 8) / 2,
                textColor
        );
    }

    private static int blendColor(int c1, int c2, float t) {
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
