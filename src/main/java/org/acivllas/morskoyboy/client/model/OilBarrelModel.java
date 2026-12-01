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

public class OilBarrelModel extends Model {
    // Регистрация слоя модели в системе вашего мода
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(MorskoyBoy.MODID, "oil_barrel"), "main");

    // Ваши части модели из Blockbench
    private final ModelPart group;
    private final ModelPart bb_main;

    public OilBarrelModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        // Получаем части модели по именам, которые вы задали в Blockbench
        this.group = root.getChild("group");
        this.bb_main = root.getChild("bb_main");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // Сетка кубов для детали "group"
        PartDefinition group = partdefinition.addOrReplaceChild("group", CubeListBuilder.create()
                        .texOffs(64, 48).addBox(-23.0F, 4.0F, -7.0F, 14.0F, 1.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-23.0F, -9.0F, -8.0F, 15.0F, 13.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 68).addBox(-24.0F, 3.0F, -8.0F, 1.0F, 1.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(64, 63).addBox(-24.0F, -9.0F, -8.0F, 1.0F, 12.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 29).addBox(-24.0F, -14.0F, -8.0F, 16.0F, 5.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(64, 17).addBox(-23.0F, -16.0F, -7.0F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.0F)),
                PartPose.offset(16.0F, 17.0F, 0.0F));

        // Сетка кубов для детали "bb_main"
        PartDefinition bb_main = partdefinition.addOrReplaceChild("bb_main", CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-8.0F, -25.0F, -8.0F, 16.0F, 2.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(62, 0).addBox(-8.0F, -1.0F, -8.0F, 16.0F, 1.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(62, 17).addBox(7.0F, -1.0F, 8.0F, 1.0F, 1.0F, 0.0F, new CubeDeformation(0.0F))
                        .texOffs(64, 33).addBox(-7.0F, -2.0F, -7.0F, 14.0F, 1.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-8.0F, -2.0F, 8.0F, 16.0F, 0.0F, 0.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(1.0F, -2.0F, 8.0F, 7.0F, 0.0F, 0.0F, new CubeDeformation(0.0F))
                        .texOffs(34, 68).addBox(-1.0F, -26.0F, -5.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Размер текстуры вашей модели 128x128
        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        // Отрисовываем обе части модели на сцене
        this.group.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.bb_main.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}