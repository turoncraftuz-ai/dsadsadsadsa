package uz.bekauz.visual.input;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import uz.bekauz.visual.gui.ClickGuiScreen;

/**
 * BEKAUZ VISUAL tugma biriktirishlari (Keybinds) boshqaruvchisi.
 * 3 ta tezkor slot + Qishki GUI/Sozlamalar tugmalarini ro'yxatdan o'tkazadi.
 */
public final class KeybindManager {
    private static final String CATEGORY = "category.bekauzvisual.main";

    public static KeyBinding quickSlot1;
    public static KeyBinding quickSlot2;
    public static KeyBinding quickSlot3;
    public static KeyBinding openSettingsKey;
    public static KeyBinding openCosmeticsKey;

    private KeybindManager() {}

    public static void register() {
        quickSlot1 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bekauzvisual.quick_slot_1",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
        ));
        quickSlot2 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bekauzvisual.quick_slot_2",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                CATEGORY
        ));
        quickSlot3 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bekauzvisual.quick_slot_3",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                CATEGORY
        ));
        openSettingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bekauzvisual.open_settings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));
        openCosmeticsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bekauzvisual.open_cosmetics",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                CATEGORY
        ));
    }

    public static void handleClientTick(MinecraftClient client) {
        if (client.player == null) {
            return;
        }
        while (quickSlot1.wasPressed()) {
            QuickSwitchManager.switchToQuickSlot(client, 0);
        }
        while (quickSlot2.wasPressed()) {
            QuickSwitchManager.switchToQuickSlot(client, 1);
        }
        while (quickSlot3.wasPressed()) {
            QuickSwitchManager.switchToQuickSlot(client, 2);
        }
        while (openSettingsKey.wasPressed()) {
            client.setScreen(new ClickGuiScreen(client.currentScreen, "ALL"));
        }
        while (openCosmeticsKey.wasPressed()) {
            client.setScreen(new ClickGuiScreen(client.currentScreen, "COSMETICS"));
        }
    }
}
