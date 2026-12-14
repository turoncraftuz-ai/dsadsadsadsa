# BEKAUZ VISUAL — Minecraft Fabric 1.21.4 Client Mod

Qishki uslubdagi client-side visual mod (Java 21, Fabric Loader 0.16.14, Fabric API 0.119.2+1.21.4, Yarn 1.21.4+build.8).

## Loyiha tuzilmasi
- `src/main/java/uz/bekauz/visual/BekauzVisualClient.java` — asosiy client kirish nuqtasi
- `src/main/java/uz/bekauz/visual/config/` — `bekauz_visual.json` saqlash va yuklash
- `src/main/java/uz/bekauz/visual/cosmetics/` — 2D atlas/tekstura kosmetikalari (`winter_cosmetics.json` orqali resource pack qo'llab-quvvatlaydi)
- `src/main/java/uz/bekauz/visual/gui/` — Asosiy Menyu, Qishki GUI • Kosmetika, Sozlamalar, HUD surish muharriri
- `src/main/java/uz/bekauz/visual/hud/` — Server IP, Nickname, Top Hotbar, 3 tezkor slot, FPS/Ping/CPS, Qishki Nishon
- `src/main/java/uz/bekauz/visual/input/` — Keybindlar va faqat qo'lga almashtirish (auto-attack va aim-assist yo'q)
- `src/main/java/uz/bekauz/visual/mixin/` — `TitleScreenMixin`, `InGameHudMixin`, `PlayerEntityRendererMixin`

## Build qilish (JAR yaratish)
### 1-usul: GitHub Actions orqali (Tavsiya etiladi)
1. Loyihani GitHub repository ga yuklang (`.github/workflows/main.yml` fayli ichida mavjud).
2. GitHub da **Actions** bo'limiga kiring (`push` qilinganda yoki `Run workflow` bosilganda ishga tushadi).
3. Build tugagach, **Artifacts** bo'limidan `bekauz-visual-1.21.4-jar` ichidagi `.jar` faylni yuklab oling.

### 2-usul: Kompyuterda Gradle orqali
1. Java 21 (JDK 21) va Gradle 8.12+ o'rnatilganligiga ishonch hosil qiling.
2. Loyiha papkasida terminal oching va buyruqni ishga tushiring:
   - `gradle build` (yoki wrapper bo'lsa `./gradlew build` / `gradlew.bat build`)
3. Tayyor mod fayli `build/libs/bekauz-visual-1.0.0.jar` manzilida hosil bo'ladi.

## O'rnatish
1. Minecraft 1.21.4 uchun **Fabric Loader** o'rnating.
2. **Fabric API (1.21.4)** va `bekauz-visual-1.0.0.jar` faylini `.minecraft/mods/` papkasiga joylashtiring.
3. O'yinni ishga tushiring!
