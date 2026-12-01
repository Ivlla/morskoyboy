package org.acivllas.morskoyboy.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.entity.OilBarrelBlockEntity;
import org.acivllas.morskoyboy.client.model.OilBarrelModel;

public class OilBarrelRenderer implements BlockEntityRenderer<OilBarrelBlockEntity> {
    // Путь к файлу текстуры бочки: assets/morskoyboy/textures/entity/oil_barrel.png
    private static final ResourceLocation TEXTURE = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/oil_barrel.png");
    private final OilBarrelModel model;

    public OilBarrelRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new OilBarrelModel(context.bakeLayer(OilBarrelModel.LAYER_LOCATION));
    }

    @Override
    public void render(OilBarrelBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        // Сдвигаем точку отрисовки в центр блока и поворачиваем модель, так как Java-модели изначально перевернуты
        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.scale(1.0F, -1.0F, -1.0F);

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(TEXTURE));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
    }
}