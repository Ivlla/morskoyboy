package org.acivllas.morskoyboy.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.acivllas.morskoyboy.MorskoyBoy;

public class OilReceiverActiveModel extends Model {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(MorskoyBoy.MODID, "oil_receiver_active"), "main");

    private final ModelPart bone;
    private final ModelPart bb_main;

    public OilReceiverActiveModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.bone = root.getChild("bone");
        this.bb_main = root.getChild("bb_main");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(66, 47).addBox(-1.0F, 4.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(66, 51).addBox(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(66, 55).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 13.0F, 0.0F));

        PartDefinition bb_main = partdefinition.addOrReplaceChild("bb_main", CubeListBuilder.create()
                        .texOffs(60, 62).addBox(-8.0F, -16.0F, -9.0F, 16.0F, 16.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(34, 32).addBox(-8.0F, -16.0F, -8.0F, 2.0F, 16.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 0).addBox(6.0F, -16.0F, -8.0F, 2.0F, 16.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(66, 59).addBox(-8.0F, -10.0F, -10.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(66, 42).addBox(-8.0F, -7.0F, -10.0F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(66, 36).addBox(-1.0F, -16.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 65).addBox(-5.0F, -3.0F, -3.0F, 10.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(66, 30).addBox(-4.0F, -5.0F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 3).addBox(-2.0F, -13.0F, 1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 6).addBox(-2.0F, -13.0F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 9).addBox(1.0F, -13.0F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 12).addBox(1.0F, -13.0F, 1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 30).addBox(-2.0F, -6.0F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(40, 30).addBox(-2.0F, -6.0F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(44, 30).addBox(1.0F, -6.0F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(48, 30).addBox(1.0F, -6.0F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        bb_main.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(0.0F, -3.0F, -8.0F, 1.0F, 17.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -17.0F, -6.0F, 1.5708F, 0.0F, 1.5708F));

        bb_main.addOrReplaceChild("cube_r2", CubeListBuilder.create()
                        .texOffs(34, 62).addBox(0.0F, -2.0F, -6.0F, 1.0F, 14.0F, 12.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.0F, -6.0F, 1.5708F, 0.0F, 1.5708F));

        bb_main.addOrReplaceChild("cube_r3", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.0F, -2.0F, -8.0F, 2.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -14.0F, 7.0F, 0.0F, 1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.bb_main.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}