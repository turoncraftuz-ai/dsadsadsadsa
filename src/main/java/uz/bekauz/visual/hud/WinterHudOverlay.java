package uz.bekauz.visual.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import uz.bekauz.visual.config.BekauzConfig;
import uz.bekauz.visual.config.ConfigManager;
import uz.bekauz.visual.gui.WinterTheme;
import uz.bekauz.visual.input.KeybindManager;

/**
 * O'yin ichidagi Qishki HUD overlay:
 * - Server nomi/IP muzli ramkada
 * - O'yinchi Nicknamei
 * - FPS, Ping, CPS ko'rsatkichlari
 * - Hotbar yonidagi 3 ta qo'shimcha tezkor slot
 * - PvP tezkor tugmalar paneli va E-inventar holati ko'rsatkichi
 */
public final class WinterHudOverlay {

    private WinterHudOverlay() {}

    public static void render(DrawContext context, MinecraftClient client) {
        BekauzConfig cfg = ConfigManager.get();
        if (!cfg.hudEnabled || client.player == null || client.options.hudHidden) {
            return;
        }

        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();

        // 1. Server nomi / IP
        if (cfg.showServerInfo) {
            BekauzConfig.HudPos pos = cfg.hudPositions.getOrDefault("serverInfo", new BekauzConfig.HudPos(12, 12));
            String serverText = resolveServerLabel(client);
            int w = Math.max(120, client.textRenderer.getWidth(serverText) + 18);
            WinterTheme.drawFrostBox(context, pos.x, pos.y, w, 22, cfg.frameBgColor, cfg.frameBorderColor);
            context.drawTextWithShadow(client.textRenderer, serverText, pos.x + 9, pos.y + 7, 0xFFE0F7FF);
        }

        // 2. O'yinchi Nicknamei
        if (cfg.showNickname) {
            BekauzConfig.HudPos pos = cfg.hudPositions.getOrDefault("nickname", new BekauzConfig.HudPos(12, 42));
            String nick = "O'yinchi: " + client.player.getName().getString();
            int w = Math.max(120, client.textRenderer.getWidth(nick) + 18);
            WinterTheme.drawFrostBox(context, pos.x, pos.y, w, 22, cfg.frameBgColor, cfg.frameBorderColor);
            context.drawTextWithShadow(client.textRenderer, nick, pos.x + 9, pos.y + 7, cfg.accentColor);
        }

        // 3. FPS, Ping, CPS ko'rsatkichlari
        if (cfg.showFps || cfg.showPing || cfg.showCps) {
            BekauzConfig.HudPos pos = cfg.hudPositions.getOrDefault("metrics", new BekauzConfig.HudPos(12, 72));
            StringBuilder sb = new StringBuilder();
            if (cfg.showFps) {
                sb.append("FPS: ").append(client.getCurrentFps());
            }
            if (cfg.showPing) {
                if (!sb.isEmpty()) sb.append("  |  ");
                sb.append("Ping: ").append(resolvePing(client)).append("ms");
            }
            if (cfg.showCps) {
                if (!sb.isEmpty()) sb.append("  |  ");
                sb.append("CPS: ").append(CpsTracker.getCps());
            }
            String text = sb.toString();
            int w = Math.max(120, client.textRenderer.getWidth(text) + 18);
            WinterTheme.drawFrostBox(context, pos.x, pos.y, w, 22, cfg.frameBgColor, cfg.frameBorderColor);
            context.drawTextWithShadow(client.textRenderer, text, pos.x + 9, pos.y + 7, 0xFFFFFFFF);
        }

        // 4. PvP tezkor tugmalar ma'lumot paneli
        if (cfg.showPvpButtons) {
            BekauzConfig.HudPos pos = cfg.hudPositions.getOrDefault("pvpPanel", new BekauzConfig.HudPos(12, 118));
            String k1 = KeybindManager.quickSlot1.getBoundKeyLocalizedText().getString();
            String k2 = KeybindManager.quickSlot2.getBoundKeyLocalizedText().getString();
            String k3 = KeybindManager.quickSlot3.getBoundKeyLocalizedText().getString();
            String pvpLabel = String.format("PvP Tez: [%s] Totem  [%s] Gap  [%s] Pearl", k1, k2, k3);
            int w = Math.max(180, client.textRenderer.getWidth(pvpLabel) + 18);
            WinterTheme.drawFrostBox(context, pos.x, pos.y, w, 24, 0xCC112B4A, cfg.accentColor);
            context.drawTextWithShadow(client.textRenderer, pvpLabel, pos.x + 9, pos.y + 8, 0xFFE6FFFA);
        }

        // 5. E tugmasi bilan boshqariladigan HUD inventar holati
        if (cfg.showInventoryBadge) {
            BekauzConfig.HudPos pos = cfg.hudPositions.getOrDefault("inventoryBadge", new BekauzConfig.HudPos(12, 150));
            boolean invOpen = client.currentScreen != null;
            String invText = invOpen ? "Inventar [E]: OCHIQ" : "Inventar [E]: Tayyor";
            int w = client.textRenderer.getWidth(invText) + 18;
            WinterTheme.drawFrostBox(context, pos.x, pos.y, w, 20, cfg.frameBgColor, cfg.frameBorderColor);
            context.drawTextWithShadow(client.textRenderer, invText, pos.x + 9, pos.y + 6, invOpen ? 0xFF5EEAD4 : 0xFFBAE6FD);
        }

        // 6. Hotbar yonida 3 ta qo'shimcha tezkor slot (hotbar tepada yoki pastda ekanligiga mos)
        if (cfg.showQuickSlots) {
            renderExtraQuickSlots(context, client, sw, sh, cfg);
        }
    }

    private static void renderExtraQuickSlots(DrawContext context, MinecraftClient client, int sw, int sh, BekauzConfig cfg) {
        int hotbarRight = (sw / 2) + 91 + 8;
        int y = cfg.hotbarAtTop ? 12 : (sh - 22);

        String[] keyLabels = {
                KeybindManager.quickSlot1.getBoundKeyLocalizedText().getString(),
                KeybindManager.quickSlot2.getBoundKeyLocalizedText().getString(),
                KeybindManager.quickSlot3.getBoundKeyLocalizedText().getString()
        };

        for (int i = 0; i < 3; i++) {
            int sx = hotbarRight + (i * 22);
            WinterTheme.drawFrostBox(context, sx, y, 20, 20, cfg.frameBgColor, cfg.frameBorderColor);
            if (i < cfg.quickSlotItems.size()) {
                Identifier id = Identifier.tryParse(cfg.quickSlotItems.get(i));
                if (id != null && Registries.ITEM.containsId(id)) {
                    Item item = Registries.ITEM.get(id);
                    context.drawItem(new ItemStack(item), sx + 2, y + 2);
                }
            }
            context.drawTextWithShadow(client.textRenderer, keyLabels[i], sx + 2, y + 12, cfg.accentColor);
        }
    }

    private static String resolveServerLabel(MinecraftClient client) {
        if (client.isInSingleplayer()) {
            return "Server: Yolg'iz o'yin (Mahalliy)";
        }
        ServerInfo info = client.getCurrentServerEntry();
        if (info != null) {
            return "Server: " + info.address;
        }
        return "Server: Tarmoqli o'yin";
    }

    private static int resolvePing(MinecraftClient client) {
        if (client.getNetworkHandler() == null || client.player == null) {
            return 0;
        }
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry != null ? entry.getLatency() : 0;
    }
}
