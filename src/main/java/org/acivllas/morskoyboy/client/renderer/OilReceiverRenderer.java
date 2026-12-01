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
import org.acivllas.morskoyboy.block.OilReceiverBlock;
import org.acivllas.morskoyboy.block.entity.OilReceiverBlockEntity;
import org.acivllas.morskoyboy.client.model.OilReceiverModel;
import org.acivllas.morskoyboy.client.model.OilReceiverActiveModel;

public class OilReceiverRenderer implements BlockEntityRenderer<OilReceiverBlockEntity> {
    private static final ResourceLocation TEXTURE_EMPTY = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/oil_receiver.png");
    private static final ResourceLocation TEXTURE_ACTIVE = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/oil_receiver_active.png");

    private final OilReceiverModel modelEmpty;
    private final OilReceiverActiveModel modelActive;

    public OilReceiverRenderer(BlockEntityRendererProvider.Context context) {
        this.modelEmpty = new OilReceiverModel(context.bakeLayer(OilReceiverModel.LAYER_LOCATION));
        this.modelActive = new OilReceiverActiveModel(context.bakeLayer(OilReceiverActiveModel.LAYER_LOCATION));
    }

    @Override
    public void render(OilReceiverBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.scale(1.0F, -1.0F, -1.0F);

        // Поворот модели в рендерере
        BlockState state = blockEntity.getBlockState();
        if (state.hasProperty(OilReceiverBlock.FACING)) {
            Direction facing = state.getValue(OilReceiverBlock.FACING);
            float rotation = facing.toYRot();
            poseStack.mulPose(Axis.YP.rotationDegrees(-rotation));
        }

        if (blockEntity.isProcessing()) {
            VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(TEXTURE_ACTIVE));
            this.modelActive.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(TEXTURE_EMPTY));
            this.modelEmpty.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        poseStack.popPose();
    }
}