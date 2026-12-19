package com.sasha.survival.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Detailed block-scale GAZ-24-10 model. Coordinates are in model pixels
 * (16 pixels = one Minecraft block); the renderer performs the world scaling.
 */
public class VolgaModel extends EntityModel<VolgaEntity> {
    private static final ResourceLocation BODY_TEX = tex("red_concrete");
    private static final ResourceLocation ROOF_TEX = tex("white_concrete");
    private static final ResourceLocation CHROME_TEX = tex("iron_block");
    private static final ResourceLocation TIRE_TEX = tex("black_concrete");
    private static final ResourceLocation GLASS_TEX = tex("light_blue_stained_glass");
    private static final ResourceLocation HEADLIGHT_TEX = tex("yellow_concrete");
    private static final ResourceLocation TAILLIGHT_TEX = tex("redstone_block");
    private static final ResourceLocation DARK_TEX = tex("gray_concrete");

    private final ModelPart body;
    private final ModelPart hood;
    private final ModelPart trunk;
    private final ModelPart cabin;
    private final ModelPart roof;
    private final ModelPart glass;
    private final ModelPart pillars;
    private final ModelPart frontGrille;
    private final ModelPart frontLights;
    private final ModelPart rearLights;
    private final ModelPart rearChrome;
    private final ModelPart sideDetails;
    private final ModelPart frontLeftTire;
    private final ModelPart frontRightTire;
    private final ModelPart rearLeftTire;
    private final ModelPart rearRightTire;
    private final ModelPart frontLeftHub;
    private final ModelPart frontRightHub;
    private final ModelPart rearLeftHub;
    private final ModelPart rearRightHub;
    private final ModelPart bumpers;

    public VolgaModel(ModelPart root) {
        body = root.getChild("body");
        hood = root.getChild("hood");
        trunk = root.getChild("trunk");
        cabin = root.getChild("cabin");
        roof = root.getChild("roof");
        glass = root.getChild("glass");
        pillars = root.getChild("pillars");
        frontGrille = root.getChild("front_grille");
        frontLights = root.getChild("front_lights");
        rearLights = root.getChild("rear_lights");
        rearChrome = root.getChild("rear_chrome");
        sideDetails = root.getChild("side_details");
        frontLeftTire = root.getChild("front_left_tire");
        frontRightTire = root.getChild("front_right_tire");
        rearLeftTire = root.getChild("rear_left_tire");
        rearRightTire = root.getChild("rear_right_tire");
        frontLeftHub = root.getChild("front_left_hub");
        frontRightHub = root.getChild("front_right_hub");
        rearLeftHub = root.getChild("rear_left_hub");
        rearRightHub = root.getChild("rear_right_hub");
        bumpers = root.getChild("bumpers");
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation("minecraft", "textures/block/" + name + ".png");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Long, low GAZ body with distinct hood and boot volumes.
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-15.0F, -10.0F, -31.0F, 30.0F, 8.0F, 62.0F)
            .texOffs(0, 72).addBox(-13.0F, -3.0F, -27.0F, 26.0F, 2.0F, 54.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("hood", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-14.0F, -13.0F, -30.0F, 28.0F, 4.0F, 19.0F)
            .texOffs(0, 80).addBox(-11.0F, -13.4F, -28.0F, 22.0F, 0.5F, 14.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("trunk", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-14.0F, -13.0F, 11.0F, 28.0F, 4.0F, 18.0F)
            .texOffs(0, 128).addBox(-11.0F, -13.4F, 14.0F, 22.0F, 0.5F, 12.0F),
            PartPose.ZERO);

        // Cabin, roof and glazing: the squared-off silhouette of the 24-10.
        root.addOrReplaceChild("cabin", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-12.0F, -25.0F, -10.0F, 24.0F, 13.0F, 25.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("roof", CubeListBuilder.create()
            .texOffs(0, 144).addBox(-11.5F, -27.0F, -8.5F, 23.0F, 2.2F, 22.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("glass", CubeListBuilder.create()
            // Front windshield, rear window and side windows.
            .texOffs(0, 0).addBox(-10.5F, -24.0F, -10.25F, 21.0F, 8.0F, 0.8F)
            .addBox(-10.5F, -24.0F, 14.45F, 21.0F, 8.0F, 0.8F)
            .addBox(-12.25F, -24.0F, -7.0F, 0.8F, 8.0F, 20.0F)
            .addBox(11.45F, -24.0F, -7.0F, 0.8F, 8.0F, 20.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("pillars", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-12.6F, -25.0F, -10.5F, 1.2F, 11.0F, 1.5F)
            .addBox(11.4F, -25.0F, -10.5F, 1.2F, 11.0F, 1.5F)
            .addBox(-12.6F, -25.0F, 13.5F, 1.2F, 11.0F, 1.5F)
            .addBox(11.4F, -25.0F, 13.5F, 1.2F, 11.0F, 1.5F)
            .addBox(-12.6F, -15.0F, -10.0F, 1.2F, 1.0F, 25.0F)
            .addBox(11.4F, -15.0F, -10.0F, 1.2F, 1.0F, 25.0F),
            PartPose.ZERO);

        // Four independent wheel assemblies. The front pair can steer.
        addWheel(root, "front_left_tire", -15.0F, -5.0F, -20.0F);
        addWheel(root, "front_right_tire", 15.0F, -5.0F, -20.0F);
        addWheel(root, "rear_left_tire", -15.0F, -5.0F, 20.0F);
        addWheel(root, "rear_right_tire", 15.0F, -5.0F, 20.0F);
        addHub(root, "front_left_hub", -15.0F, -5.0F, -20.0F);
        addHub(root, "front_right_hub", 15.0F, -5.0F, -20.0F);
        addHub(root, "rear_left_hub", -15.0F, -5.0F, 20.0F);
        addHub(root, "rear_right_hub", 15.0F, -5.0F, 20.0F);

        // Front: chrome grille and bumper, separate glass headlights and amber indicators.
        root.addOrReplaceChild("front_grille", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5.0F, -10.0F, -32.0F, 10.0F, 5.0F, 1.0F)
            .addBox(-4.0F, -9.0F, -32.7F, 1.0F, 3.0F, 0.8F)
            .addBox(-2.0F, -9.0F, -32.7F, 1.0F, 3.0F, 0.8F)
            .addBox(1.0F, -9.0F, -32.7F, 1.0F, 3.0F, 0.8F)
            .addBox(3.0F, -9.0F, -32.7F, 1.0F, 3.0F, 0.8F),
            PartPose.ZERO);
        root.addOrReplaceChild("front_lights", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-13.0F, -10.0F, -32.0F, 5.0F, 4.0F, 1.2F)
            .addBox(8.0F, -10.0F, -32.0F, 5.0F, 4.0F, 1.2F)
            .addBox(-14.0F, -7.0F, -31.8F, 2.0F, 2.0F, 1.0F)
            .addBox(12.0F, -7.0F, -31.8F, 2.0F, 2.0F, 1.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("rear_lights", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-13.0F, -10.0F, 31.0F, 5.0F, 4.0F, 1.2F)
            .addBox(8.0F, -10.0F, 31.0F, 5.0F, 4.0F, 1.2F)
            .addBox(-14.0F, -7.0F, 31.2F, 2.0F, 2.0F, 1.0F)
            .addBox(12.0F, -7.0F, 31.2F, 2.0F, 2.0F, 1.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("rear_chrome", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.5F, -4.0F, 31.0F, 9.0F, 2.0F, 0.7F)
            .addBox(-4.5F, -4.0F, -32.0F, 9.0F, 2.0F, 0.7F),
            PartPose.ZERO);
        root.addOrReplaceChild("side_details", CubeListBuilder.create()
            // Chrome waistline, door handles and wing mirrors.
            .texOffs(0, 0).addBox(-15.3F, -8.0F, -10.0F, 0.6F, 0.6F, 25.0F)
            .addBox(14.7F, -8.0F, -10.0F, 0.6F, 0.6F, 25.0F)
            .addBox(-15.8F, -15.0F, -7.0F, 2.0F, 1.0F, 2.0F)
            .addBox(13.8F, -15.0F, -7.0F, 2.0F, 1.0F, 2.0F)
            .addBox(-16.0F, -18.0F, -10.0F, 2.0F, 1.0F, 3.0F)
            .addBox(14.0F, -18.0F, -10.0F, 2.0F, 1.0F, 3.0F)
            .addBox(-16.0F, -18.0F, 12.0F, 2.0F, 1.0F, 3.0F)
            .addBox(14.0F, -18.0F, 12.0F, 2.0F, 1.0F, 3.0F),
            PartPose.ZERO);

        root.addOrReplaceChild("bumpers", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-15.5F, -8.0F, -33.0F, 31.0F, 3.0F, 3.0F)
            .addBox(-15.5F, -8.0F, 30.0F, 31.0F, 3.0F, 3.0F),
            PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 192);
    }

    private static void addWheel(PartDefinition root, String name, float x, float y, float z) {
        root.addOrReplaceChild(name, CubeListBuilder.create()
            // Overlapping bars make a much rounder octagonal tire than one big cube.
            .texOffs(0, 0).addBox(-2.5F, -4.0F, -5.0F, 5.0F, 8.0F, 10.0F)
            .addBox(-2.5F, -5.0F, -4.0F, 5.0F, 10.0F, 8.0F),
            PartPose.offset(x, y, z));
    }

    private static void addHub(PartDefinition root, String name, float x, float y, float z) {
        root.addOrReplaceChild(name, CubeListBuilder.create()
            .texOffs(0, 0).addBox(-2.8F, -2.8F, -2.8F, 0.6F, 5.6F, 5.6F)
            .addBox(2.2F, -2.8F, -2.8F, 0.6F, 5.6F, 5.6F)
            .addBox(-3.0F, -1.0F, -1.0F, 0.5F, 2.0F, 2.0F)
            .addBox(2.5F, -1.0F, -1.0F, 0.5F, 2.0F, 2.0F),
            PartPose.offset(x, y, z));
    }

    @Override
    public void setupAnim(VolgaEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float spin = ageInTicks * entity.getRenderSpeed() * 3.2F;
        float steer = entity.getRenderSteering() * 0.42F;

        frontLeftTire.xRot = spin;
        frontRightTire.xRot = spin;
        rearLeftTire.xRot = spin;
        rearRightTire.xRot = spin;
        frontLeftHub.xRot = spin;
        frontRightHub.xRot = spin;
        rearLeftHub.xRot = spin;
        rearRightHub.xRot = spin;

        frontLeftTire.yRot = steer;
        frontRightTire.yRot = steer;
        frontLeftHub.yRot = steer;
        frontRightHub.yRot = steer;
    }

    private static void draw(ModelPart part, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay, ResourceLocation texture) {
        part.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)),
            light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void renderCar(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        draw(body, pose, buffers, light, overlay, BODY_TEX);
        draw(hood, pose, buffers, light, overlay, BODY_TEX);
        draw(trunk, pose, buffers, light, overlay, BODY_TEX);
        draw(cabin, pose, buffers, light, overlay, BODY_TEX);
        draw(roof, pose, buffers, light, overlay, ROOF_TEX);
        glass.render(pose, buffers.getBuffer(RenderType.entityTranslucent(GLASS_TEX)),
            light, overlay, 0.82F, 0.92F, 1.0F, 0.82F);
        draw(pillars, pose, buffers, light, overlay, CHROME_TEX);
        draw(frontGrille, pose, buffers, light, overlay, CHROME_TEX);
        draw(frontLights, pose, buffers, light, overlay, HEADLIGHT_TEX);
        draw(rearLights, pose, buffers, light, overlay, TAILLIGHT_TEX);
        draw(rearChrome, pose, buffers, light, overlay, CHROME_TEX);
        draw(sideDetails, pose, buffers, light, overlay, CHROME_TEX);
        draw(bumpers, pose, buffers, light, overlay, CHROME_TEX);

        draw(frontLeftTire, pose, buffers, light, overlay, TIRE_TEX);
        draw(frontRightTire, pose, buffers, light, overlay, TIRE_TEX);
        draw(rearLeftTire, pose, buffers, light, overlay, TIRE_TEX);
        draw(rearRightTire, pose, buffers, light, overlay, TIRE_TEX);
        draw(frontLeftHub, pose, buffers, light, overlay, CHROME_TEX);
        draw(frontRightHub, pose, buffers, light, overlay, CHROME_TEX);
        draw(rearLeftHub, pose, buffers, light, overlay, CHROME_TEX);
        draw(rearRightHub, pose, buffers, light, overlay, CHROME_TEX);
    }
}
