package com.sasha.survival.client.model;

import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class VolgaModel extends EntityModel<VolgaEntity> {
    private final ModelPart body;
    private final ModelPart cabin;
    private final ModelPart frontLeft;
    private final ModelPart frontRight;
    private final ModelPart rearLeft;
    private final ModelPart rearRight;

    public VolgaModel(ModelPart root) {
        body = root.getChild("body");
        cabin = root.getChild("cabin");
        frontLeft = root.getChild("front_left");
        frontRight = root.getChild("front_right");
        rearLeft = root.getChild("rear_left");
        rearRight = root.getChild("rear_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-8F, -5F, -14F, 16F, 4F, 28F, CubeDeformation.NONE), PartPose.ZERO);
        root.addOrReplaceChild("cabin", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-6F, -12F, -7F, 12F, 7F, 15F, CubeDeformation.NONE), PartPose.ZERO);
        root.addOrReplaceChild("front_left", CubeListBuilder.create().texOffs(0, 54)
            .addBox(-9F, -4F, -10F, 3F, 7F, 5F, CubeDeformation.NONE), PartPose.ZERO);
        root.addOrReplaceChild("front_right", CubeListBuilder.create().texOffs(0, 54)
            .addBox(6F, -4F, -10F, 3F, 7F, 5F, CubeDeformation.NONE), PartPose.ZERO);
        root.addOrReplaceChild("rear_left", CubeListBuilder.create().texOffs(0, 54)
            .addBox(-9F, -4F, 6F, 3F, 7F, 5F, CubeDeformation.NONE), PartPose.ZERO);
        root.addOrReplaceChild("rear_right", CubeListBuilder.create().texOffs(0, 54)
            .addBox(6F, -4F, 6F, 3F, 7F, 5F, CubeDeformation.NONE), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(VolgaEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float spin = ageInTicks * 0.8F;
        frontLeft.xRot = spin;
        frontRight.xRot = spin;
        rearLeft.xRot = spin;
        rearRight.xRot = spin;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
            com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
        body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        cabin.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        frontLeft.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        frontRight.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        rearLeft.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        rearRight.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
