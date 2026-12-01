package org.acivllas.morskoyboy.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.entity.TeamFlagBlockEntity;
import org.acivllas.morskoyboy.client.model.TeamFlagModel;

public class TeamFlagRenderer implements BlockEntityRenderer<TeamFlagBlockEntity> {
    private static final ResourceLocation TEXTURE_RED = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/flag_red.png");
    private static final ResourceLocation TEXTURE_BLUE = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/flag_blue.png");
    private static final ResourceLocation TEXTURE_DEFAULT = new ResourceLocation(MorskoyBoy.MODID, "textures/entity/flag_default.png");

    private final TeamFlagModel model;

    public TeamFlagRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new TeamFlagModel(context.bakeLayer(TeamFlagModel.LAYER_LOCATION));
    }

    @Override
    public void render(TeamFlagBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.scale(1.0F, -1.0F, -1.0F);

        String team = blockEntity.getFlagTeam().toLowerCase();
        ResourceLocation textureToUse;
        if (team.equals("red")) {
            textureToUse = TEXTURE_RED;
        } else if (team.equals("blue")) {
            textureToUse = TEXTURE_BLUE;
        } else {
            textureToUse = TEXTURE_DEFAULT;
        }

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(textureToUse));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
    }
}