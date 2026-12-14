package uz.bekauz.visual.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uz.bekauz.visual.config.ConfigManager;
import uz.bekauz.visual.hud.CrosshairRenderer;

/**
 * InGameHud Mixin:
 * - Hotbarni ekranning tepasiga ko'chiradi (sozlamada pastga qaytarish mumkin).
 * - Standart nishonni tanlangan qishki nishonga almashtiradi.
 */
@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(method = "renderHotbar", at = @At("HEAD"))
    private void bekauz$shiftHotbarTopHead(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (ConfigManager.get().hudEnabled && ConfigManager.get().hotbarAtTop) {
            MinecraftClient client = MinecraftClient.getInstance();
            int sh = client.getWindow().getScaledHeight();
            context.getMatrices().push();
            context.getMatrices().translate(0.0F, -(sh - 34.0F), 0.0F);
        }
    }

    @Inject(method = "renderHotbar", at = @At("RETURN"))
    private void bekauz$shiftHotbarTopReturn(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (ConfigManager.get().hudEnabled && ConfigManager.get().hotbarAtTop) {
            context.getMatrices().pop();
        }
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void bekauz$renderWinterCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (!ConfigManager.get().customCrosshairEnabled) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.getPerspective().isFirstPerson() && !client.options.hudHidden) {
            CrosshairRenderer.render(
                    context,
                    client.getWindow().getScaledWidth(),
                    client.getWindow().getScaledHeight()
            );
            ci.cancel();
        }
    }
}
