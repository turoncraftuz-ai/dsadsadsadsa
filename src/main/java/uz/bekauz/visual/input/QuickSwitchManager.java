package uz.bekauz.visual.input;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;
import uz.bekauz.visual.config.ConfigManager;

/**
 * PvP da tez almashtirish uchun inventardan buyumni faqat qo'lga oluvchi modul.
 * Avtomatik hujum (auto-attack) yoki noqonuniy paketlar YO'Q.
 */
public final class QuickSwitchManager {

    private QuickSwitchManager() {}

    /**
     * 0..2 indeksli qo'shimcha tezkor slotga biriktirilgan buyumni qo'lga oladi.
     */
    public static boolean switchToQuickSlot(MinecraftClient client, int quickIndex) {
        if (quickIndex < 0 || quickIndex >= ConfigManager.get().quickSlotItems.size()) {
            return false;
        }
        String itemId = ConfigManager.get().quickSlotItems.get(quickIndex);
        return switchToItem(client, itemId);
    }

    /**
     * Berilgan item ID ni hotbar yoki inventardan topib, asosiy qo'lga almashtiradi.
     */
    public static boolean switchToItem(MinecraftClient client, String itemId) {
        if (client.player == null || client.interactionManager == null) {
            return false;
        }
        Identifier id = Identifier.tryParse(itemId);
        if (id == null || !Registries.ITEM.containsId(id)) {
            return false;
        }
        Item targetItem = Registries.ITEM.get(id);
        PlayerInventory inventory = client.player.getInventory();

        // 1. Avval hotbardan (0..8) qidiramiz
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inventory.getStack(i);
            if (!stack.isEmpty() && stack.isOf(targetItem)) {
                inventory.selectedSlot = i;
                return true;
            }
        }

        // 2. Asosiy inventardan (9..35) topilsa, joriy hotbar sloti bilan vanilla SWAP qilamiz
        if (client.currentScreen == null) {
            for (int i = 9; i < 36; i++) {
                ItemStack stack = inventory.getStack(i);
                if (!stack.isEmpty() && stack.isOf(targetItem)) {
                    int currentHotbar = inventory.selectedSlot;
                    client.interactionManager.clickSlot(
                            client.player.playerScreenHandler.syncId,
                            i,
                            currentHotbar,
                            SlotActionType.SWAP,
                            client.player
                    );
                    return true;
                }
            }
        }
        return false;
    }
}
