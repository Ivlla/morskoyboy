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
import org.acivllas.morskoyboy.block.OreReceiverBlock;
import org.acivllas.morskoyboy.block.entity.OreReceiverBlockEntity;
import org.acivllas.morskoyboy.client.model.OreReceiverActiveModel;
import org.acivllas.morskoyboy.client.model.OreReceiverModel;

public class OreReceiverRenderer implements BlockEntityRenderer<OreReceiverBlockEntity> {
    private static final ResourceLocation TEXTURE_EMPTY = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/ore_receiver.png");
    private static final ResourceLocation TEXTURE_ACTIVE = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/ore_receiver_active.png");

    private final OreReceiverModel modelEmpty;
    private final OreReceiverActiveModel modelActive;

    public OreReceiverRenderer(BlockEntityRendererProvider.Context context) {
        this.modelEmpty = new OreReceiverModel(context.bakeLayer(OreReceiverModel.LAYER_LOCATION));
        this.modelActive = new OreReceiverActiveModel(context.bakeLayer(OreReceiverActiveModel.LAYER_LOCATION));
    }

    @Override
    public void render(OreReceiverBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.scale(1.0F, -1.0F, -1.0F);

        // Поворот модели на основе логического FACING
        BlockState state = blockEntity.getBlockState();
        if (state.hasProperty(OreReceiverBlock.FACING)) {
            Direction facing = state.getValue(OreReceiverBlock.FACING);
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