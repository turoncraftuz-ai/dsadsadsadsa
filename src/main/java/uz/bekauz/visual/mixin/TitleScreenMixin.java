package uz.bekauz.visual.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uz.bekauz.visual.config.ConfigManager;
import uz.bekauz.visual.gui.WinterTitleScreenHelper;

/**
 * TitleScreen ga qishki aurora fon, qor yog'ishi va o'zbekcha tugmalar tartibini qo'shadi.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void bekauz$replaceTitleButtons(CallbackInfo ci) {
        if (!ConfigManager.get().winterTitleEnabled) {
            return;
        }
        this.clearChildren();
        WinterTitleScreenHelper.buildWinterButtons(this, this::addDrawableChild);
    }

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void bekauz$renderWinterBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!ConfigManager.get().winterTitleEnabled) {
            return;
        }
        WinterTitleScreenHelper.renderWinterBackground(context, this, delta);
        ci.cancel();
    }
}
