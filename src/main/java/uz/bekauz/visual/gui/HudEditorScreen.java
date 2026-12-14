package uz.bekauz.visual.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import uz.bekauz.visual.config.BekauzConfig;
import uz.bekauz.visual.config.ConfigManager;

import java.util.Map;

/**
 * HUD elementlarini ekranda sichqoncha bilan surib joylashtirish muharriri.
 */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private String draggingKey = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Joylashuv Muharriri"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.addDrawableChild(new WinterButtonWidget(
                this.width / 2 - 70, this.height - 34, 140, 22,
                Text.literal("✓ Saqlash va Ortga"),
                b -> close()
        ));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (Map.Entry<String, BekauzConfig.HudPos> entry : ConfigManager.get().hudPositions.entrySet()) {
                BekauzConfig.HudPos pos = entry.getValue();
                if (mouseX >= pos.x && mouseX <= pos.x + 150 && mouseY >= pos.y && mouseY <= pos.y + 24) {
                    draggingKey = entry.getKey();
                    dragOffsetX = (int) mouseX - pos.x;
                    dragOffsetY = (int) mouseY - pos.y;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingKey != null) {
            BekauzConfig.HudPos pos = ConfigManager.get().hudPositions.get(draggingKey);
            if (pos != null) {
                pos.x = Math.max(4, Math.min(this.width - 154, (int) mouseX - dragOffsetX));
                pos.y = Math.max(4, Math.min(this.height - 44, (int) mouseY - dragOffsetY));
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingKey != null) {
            draggingKey = null;
            ConfigManager.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x8804101E);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "HUD ramkalarini sichqoncha bilan surib joylashtiring",
                this.width / 2, 14, 0xFFE0F7FF
        );

        for (Map.Entry<String, BekauzConfig.HudPos> entry : ConfigManager.get().hudPositions.entrySet()) {
            BekauzConfig.HudPos pos = entry.getValue();
            boolean active = entry.getKey().equals(draggingKey);
            WinterTheme.drawFrostBox(
                    context, pos.x, pos.y, 150, 22,
                    active ? 0xE6154370 : WinterTheme.ICE_BG,
                    active ? WinterTheme.AURORA_CYAN : WinterTheme.ICE_BORDER
            );
            context.drawTextWithShadow(this.textRenderer, "✥ " + entry.getKey(), pos.x + 8, pos.y + 7, 0xFFFFFFFF);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ConfigManager.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
