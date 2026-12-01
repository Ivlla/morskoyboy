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
import org.acivllas.morskoyboy.block.TerminalBlock;
import org.acivllas.morskoyboy.block.entity.TerminalBlockEntity;
import org.acivllas.morskoyboy.client.model.TerminalModel;

public class TerminalRenderer implements BlockEntityRenderer<TerminalBlockEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/terminal.png");
    private final TerminalModel model;

    public TerminalRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new TerminalModel(context.bakeLayer(TerminalModel.LAYER_LOCATION));
    }

    @Override
    public void render(TerminalBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.scale(1.0F, -1.0F, -1.0F);

        BlockState state = blockEntity.getBlockState();
        if (state.hasProperty(TerminalBlock.FACING)) {
            Direction facing = state.getValue(TerminalBlock.FACING);
            float rotation = facing.toYRot();
            poseStack.mulPose(Axis.YP.rotationDegrees(-rotation));
        }

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(TEXTURE));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
    }
}