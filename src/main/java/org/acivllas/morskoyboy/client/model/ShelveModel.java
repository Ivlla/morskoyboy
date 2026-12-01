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

public class ShelveModel extends Model {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(MorskoyBoy.MODID, "shelf"), "main");
    private final ModelPart bone;

    public ShelveModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.bone = root.getChild("bone");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create()
                        .texOffs(0, 62).addBox(-11.0F, -1.0F, 0.0F, 16.0F, 1.0F, 30.0F, new CubeDeformation(0.0F))
                        .texOffs(92, 0).addBox(-11.0F, -6.0F, -1.0F, 1.0F, 32.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 93).addBox(-11.0F, -6.0F, 30.0F, 1.0F, 32.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(92, 33).addBox(4.0F, -6.0F, -1.0F, 1.0F, 32.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(92, 66).addBox(4.0F, -6.0F, 30.0F, 1.0F, 32.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-11.0F, 19.0F, 0.0F, 16.0F, 1.0F, 30.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 31).addBox(-11.0F, 9.0F, 0.0F, 16.0F, 1.0F, 30.0F, new CubeDeformation(0.0F))
                        .texOffs(4, 93).addBox(-5.0F, -7.0F, 20.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(96, 11).addBox(-5.0F, 6.0F, 12.0F, 6.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(96, 19).addBox(-7.0F, -5.0F, 11.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(96, 0).addBox(-7.0F, 3.0F, 5.0F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(54, 93).addBox(-7.0F, 15.0F, 10.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(28, 93).addBox(-8.0F, 15.0F, 20.0F, 7.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(3.0F, -2.0F, -15.0F)); // Смещение Z изменено на -15.0F для точного центрирования

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}