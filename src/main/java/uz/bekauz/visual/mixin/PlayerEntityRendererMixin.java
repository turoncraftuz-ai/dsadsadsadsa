package uz.bekauz.visual.mixin;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uz.bekauz.visual.cosmetics.Cosmetic2DFeatureRenderer;

/**
 * PlayerEntityRenderer ga 2D atlas kosmetika qatlamini qo'shadi (3D modelsiz).
 */
@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void bekauz$add2DCosmeticLayer(EntityRendererFactory.Context ctx, boolean slim, CallbackInfo ci) {
        PlayerEntityRenderer renderer = (PlayerEntityRenderer) (Object) this;
        renderer.addFeature(new Cosmetic2DFeatureRenderer(renderer));
    }
}
