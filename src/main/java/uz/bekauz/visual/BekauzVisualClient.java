package uz.bekauz.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import uz.bekauz.visual.config.ConfigManager;
import uz.bekauz.visual.cosmetics.CosmeticRegistry;
import uz.bekauz.visual.cosmetics.WinterParticleTicker;
import uz.bekauz.visual.hud.CpsTracker;
import uz.bekauz.visual.hud.WinterHudOverlay;
import uz.bekauz.visual.input.KeybindManager;

/**
 * BEKAUZ VISUAL — Minecraft Fabric 1.21.4 Client-Side Visual Mod asosiy kirish nuqtasi.
 * Faqat mijoz (client) tomonida ishlaydi, serverga qo'shimcha paket yubormaydi.
 */
public class BekauzVisualClient implements ClientModInitializer {
    public static final String MOD_ID = "bekauzvisual";
    private static boolean wasLeftMouseDown = false;

    @Override
    public void onInitializeClient() {
        // 1. JSON konfiguratsiyani yuklash
        ConfigManager.load();

        // 2. Tugma biriktirishlarini (keybinds) ro'yxatdan o'tkazish
        KeybindManager.register();

        // 3. Resource pack yuklanganda 2D kosmetika atlasini qayta o'qish
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public Identifier getFabricId() {
                        return Identifier.of(MOD_ID, "cosmetics_reload");
                    }

                    @Override
                    public void reload(ResourceManager manager) {
                        CosmeticRegistry.reloadFromResources();
                    }
                }
        );

        // 4. Har tick: tezkor slotlar, GUI tugmalari, CPS va qor zarrachalari
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            KeybindManager.handleClientTick(client);
            WinterParticleTicker.onClientTick(client);
            trackMouseClicks(client);
        });

        // 5. O'yin ichidagi qishki HUD ni chizish
        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                WinterHudOverlay.render(drawContext, MinecraftClient.getInstance())
        );
    }

    private static void trackMouseClicks(MinecraftClient client) {
        if (client.getWindow() == null || client.currentScreen != null) {
            wasLeftMouseDown = false;
            return;
        }
        boolean isDown = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (isDown && !wasLeftMouseDown) {
            CpsTracker.recordLeftClick();
        }
        wasLeftMouseDown = isDown;
    }
}
