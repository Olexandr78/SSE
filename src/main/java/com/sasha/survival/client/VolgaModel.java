package com.sasha.survival.client;

import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Low-poly GAZ-24-10 body assembled from separate painted parts. */
public class VolgaModel extends EntityModel<VolgaEntity> {
    private final ModelPart body;
    private final ModelPart cabin;
    private final ModelPart glass;
    private final ModelPart wheels;
    private final ModelPart bumpers;
    private final ModelPart details;

    public VolgaModel(ModelPart root) {
        body = root.getChild("body");
        cabin = root.getChild("cabin");
        glass = root.getChild("glass");
        wheels = root.getChild("wheels");
        bumpers = root.getChild("bumpers");
        details = root.getChild("details");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-15.0F, -10.0F, -31.0F, 30.0F, 8.0F, 62.0F)
            .texOffs(0, 72).addBox(-14.0F, -13.0F, -29.0F, 28.0F, 4.0F, 18.0F)
            .texOffs(0, 96).addBox(-14.0F, -13.0F, 11.0F, 28.0F, 4.0F, 17.0F),
            PartPose.ZERO);

        root.addOrReplaceChild("cabin", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-12.0F, -25.0F, -10.0F, 24.0F, 13.0F, 25.0F)
            .texOffs(0, 160).addBox(-11.0F, -27.0F, -8.0F, 22.0F, 2.0F, 21.0F),
            PartPose.ZERO);

        root.addOrReplaceChild("glass", CubeListBuilder.create()
            // Windshield and rear window, plus two side window panels.
            .texOffs(0, 0).addBox(-10.5F, -24.0F, -10.2F, 21.0F, 8.0F, 1.0F)
            .addBox(-10.5F, -24.0F, 14.2F, 21.0F, 8.0F, 1.0F)
            .addBox(-12.2F, -24.0F, -7.0F, 1.0F, 8.0F, 20.0F)
            .addBox(11.2F, -24.0F, -7.0F, 1.0F, 8.0F, 20.0F),
            PartPose.ZERO);

        root.addOrReplaceChild("wheels", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-17.0F, -8.0F, -23.0F, 4.0F, 11.0F, 9.0F)
            .addBox(13.0F, -8.0F, -23.0F, 4.0F, 11.0F, 9.0F)
            .addBox(-17.0F, -8.0F, 14.0F, 4.0F, 11.0F, 9.0F)
            .addBox(13.0F, -8.0F, 14.0F, 4.0F, 11.0F, 9.0F),
            PartPose.ZERO);

        root.addOrReplaceChild("bumpers", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-15.5F, -8.0F, -33.0F, 31.0F, 3.0F, 3.0F)
            .addBox(-15.5F, -8.0F, 30.0F, 31.0F, 3.0F, 3.0F),
            PartPose.ZERO);

        root.addOrReplaceChild("details", CubeListBuilder.create()
            // Front grille and four square headlights.
            .texOffs(0, 0).addBox(-5.0F, -9.0F, -32.0F, 10.0F, 5.0F, 1.0F)
            .addBox(-13.0F, -10.0F, -32.0F, 5.0F, 4.0F, 1.0F)
            .addBox(8.0F, -10.0F, -32.0F, 5.0F, 4.0F, 1.0F)
            // Rear lights.
            .addBox(-13.0F, -10.0F, 31.0F, 5.0F, 4.0F, 1.0F)
            .addBox(8.0F, -10.0F, 31.0F, 5.0F, 4.0F, 1.0F),
            PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 192);
    }

    @Override
    public void setupAnim(VolgaEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // No limb animation: this is a rigid car body.
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack pose,
                               com.mojang.blaze3d.vertex.VertexConsumer consumer,
                               int light, int overlay, float red, float green, float blue, float alpha) {
        body.render(pose, consumer, light, overlay, red, green, blue, alpha);
        cabin.render(pose, consumer, light, overlay, red, green, blue, alpha);
        glass.render(pose, consumer, light, overlay, red, green, blue, alpha);
        wheels.render(pose, consumer, light, overlay, red, green, blue, alpha);
        bumpers.render(pose, consumer, light, overlay, red, green, blue, alpha);
        details.render(pose, consumer, light, overlay, red, green, blue, alpha);
    }

    public void renderBody(com.mojang.blaze3d.vertex.PoseStack pose,
                           net.minecraft.client.renderer.MultiBufferSource buffers,
                           int light, int overlay) {
        body.render(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(
            new net.minecraft.resources.ResourceLocation("minecraft", "textures/block/light_gray_concrete.png"))),
            light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        cabin.render(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(
            new net.minecraft.resources.ResourceLocation("minecraft", "textures/block/light_gray_concrete.png"))),
            light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        bumpers.render(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(
            new net.minecraft.resources.ResourceLocation("minecraft", "textures/block/gray_concrete.png"))),
            light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        details.render(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(
            new net.minecraft.resources.ResourceLocation("minecraft", "textures/block/white_concrete.png"))),
            light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        glass.render(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(
            new net.minecraft.resources.ResourceLocation("minecraft", "textures/block/light_blue_stained_glass.png"))),
            light, overlay, 1.0F, 1.0F, 1.0F, 0.72F);
        wheels.render(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(
            new net.minecraft.resources.ResourceLocation("minecraft", "textures/block/black_concrete.png"))),
            light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
