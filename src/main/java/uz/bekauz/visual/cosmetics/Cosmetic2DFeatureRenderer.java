package uz.bekauz.visual.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import uz.bekauz.visual.config.ConfigManager;

/**
 * 2D Tekstura / Atlas asosidagi kosmetika rendereri (3D model ishlatmaydi).
 * Minecraft 1.21.4 PlayerEntityRenderState arxitekturasiga moslangan.
 */
public class Cosmetic2DFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {

    public Cosmetic2DFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            PlayerEntityRenderState state,
            float limbAngle,
            float limbDistance
    ) {
        if (!ConfigManager.get().cosmeticsEnabled || state.invisible) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }

        // Client-side kosmetikani mahalliy o'yinchida ko'rsatish (serverga paket yubormasdan)
        if (!state.name.equals(client.player.getName().getString())) {
            return;
        }

        VertexConsumer consumer = vertexConsumers.getBuffer(
                RenderLayer.getEntityCutoutNoCull(CosmeticRegistry.getAtlasTexture())
        );

        for (CosmeticItem item : CosmeticRegistry.getAll()) {
            if (!CosmeticRegistry.isEquipped(item.id())) {
                continue;
            }
            if (item.category() == CosmeticCategory.TRAILS || item.category() == CosmeticCategory.SNOW_PARTICLES) {
                continue;
            }

            matrices.push();
            if (item.category() == CosmeticCategory.HATS || item.category() == CosmeticCategory.GLASSES) {
                this.getContextModel().head.rotate(matrices);
                matrices.translate(0.0F, -item.offsetY(), item.category() == CosmeticCategory.GLASSES ? -0.27F : 0.0F);
            } else if (item.category() == CosmeticCategory.SHOULDER) {
                this.getContextModel().body.rotate(matrices);
                matrices.translate(0.32F, -item.offsetY(), 0.0F);
            }

            draw2DAtlasQuad(matrices, consumer, light, item);
            matrices.pop();
        }
    }

    /**
     * 3D model o'rniga toza 2D tekstura/sprite quad chizadi.
     */
    private void draw2DAtlasQuad(MatrixStack matrices, VertexConsumer consumer, int light, CosmeticItem item) {
        float half = item.scale() * 0.5F;
        float u0 = (float) item.u() / CosmeticRegistry.getAtlasWidth();
        float v0 = (float) item.v() / CosmeticRegistry.getAtlasHeight();
        float u1 = (float) (item.u() + item.width()) / CosmeticRegistry.getAtlasWidth();
        float v1 = (float) (item.v() + item.height()) / CosmeticRegistry.getAtlasHeight();

        MatrixStack.Entry entry = matrices.peek();
        Matrix4f pose = entry.getPositionMatrix();

        consumer.vertex(pose, -half, -half, 0.0F).color(255, 255, 255, 255)
                .texture(u0, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, -1);
        consumer.vertex(pose, -half, half, 0.0F).color(255, 255, 255, 255)
                .texture(u0, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, -1);
        consumer.vertex(pose, half, half, 0.0F).color(255, 255, 255, 255)
                .texture(u1, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, -1);
        consumer.vertex(pose, half, -half, 0.0F).color(255, 255, 255, 255)
                .texture(u1, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, -1);
    }
}
