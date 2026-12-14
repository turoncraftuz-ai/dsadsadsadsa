package uz.bekauz.visual.cosmetics;

/**
 * 2D atlas / tekstura asosidagi bitta kosmetik element modeli (3D model emas).
 */
public record CosmeticItem(
        String id,
        String name,
        CosmeticCategory category,
        int u,
        int v,
        int width,
        int height,
        float offsetY,
        float scale
) {
}
