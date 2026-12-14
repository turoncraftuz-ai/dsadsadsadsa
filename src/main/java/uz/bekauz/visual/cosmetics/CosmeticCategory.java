package uz.bekauz.visual.cosmetics;

/**
 * Qishki 2D kosmetika kategoriyalari.
 */
public enum CosmeticCategory {
    HATS("Shapkalar"),
    GLASSES("Ko'zoynak"),
    SHOULDER("Yelka aksessuarlari"),
    TRAILS("Iz effektlari"),
    SNOW_PARTICLES("Qor zarrachalari");

    private final String titleUz;

    CosmeticCategory(String titleUz) {
        this.titleUz = titleUz;
    }

    public String getTitleUz() {
        return titleUz;
    }
}
