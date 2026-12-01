package org.acivllas.morskoyboy.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.ShelveBlock;
import org.acivllas.morskoyboy.block.entity.ShelveBlockEntity;
import org.acivllas.morskoyboy.client.model.ShelveModel;

public class ShelveRenderer implements BlockEntityRenderer<ShelveBlockEntity> {
    private static final ResourceLocation TEXTURE_EMPTY = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/shelf_empty.png");
    private static final ResourceLocation TEXTURE_FILLED = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/shelf_filled.png");
    private final ShelveModel model;

    public ShelveRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new ShelveModel(context.bakeLayer(ShelveModel.LAYER_LOCATION));
    }

    @Override
    public void render(ShelveBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        // Сдвиг в центр блока
        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.scale(1.0F, -1.0F, -1.0F);

        // Вращение модели на основе FACING
        BlockState state = blockEntity.getBlockState();
        if (state.hasProperty(ShelveBlock.FACING)) {
            Direction facing = state.getValue(ShelveBlock.FACING);
            float rotation = facing.toYRot();
            poseStack.mulPose(Axis.YP.rotationDegrees(-rotation));
        }

        ResourceLocation texture = blockEntity.hasItems() ? TEXTURE_FILLED : TEXTURE_EMPTY;
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(texture));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
    }
}