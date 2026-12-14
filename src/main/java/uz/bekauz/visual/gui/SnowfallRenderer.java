package uz.bekauz.visual.gui;

import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Menyu va GUI ekranlari uchun qor uchqunlari animatsiyasi.
 */
public class SnowfallRenderer {
    private final List<Flake> flakes = new ArrayList<>();
    private final Random random = new Random();
    private int lastWidth = -1;
    private int lastHeight = -1;

    public void render(DrawContext context, int width, int height, float delta) {
        if (width != lastWidth || height != lastHeight || flakes.isEmpty()) {
            initFlakes(width, height);
            lastWidth = width;
            lastHeight = height;
        }

        for (Flake f : flakes) {
            f.y += f.speedY * Math.max(0.5F, delta);
            f.x += (float) Math.sin(f.y * 0.03F + f.phase) * 0.35F;

            if (f.y > height + 6) {
                f.y = -6;
                f.x = random.nextFloat() * width;
            }
            int ix = (int) f.x;
            int iy = (int) f.y;
            int color = (f.alpha << 24) | 0x00E6F7FF;
            context.fill(ix, iy, ix + f.size, iy + f.size, color);
        }
    }

    private void initFlakes(int width, int height) {
        flakes.clear();
        int count = Math.max(40, (width * height) / 16000);
        for (int i = 0; i < count; i++) {
            flakes.add(new Flake(
                    random.nextFloat() * width,
                    random.nextFloat() * height,
                    0.8F + random.nextFloat() * 1.4F,
                    1 + random.nextInt(3),
                    120 + random.nextInt(125),
                    random.nextFloat() * 6.28F
            ));
        }
    }

    private static final class Flake {
        float x, y, speedY, phase;
        int size, alpha;

        Flake(float x, float y, float speedY, int size, int alpha, float phase) {
            this.x = x;
            this.y = y;
            this.speedY = speedY;
            this.size = size;
            this.alpha = alpha;
            this.phase = phase;
        }
    }
}
