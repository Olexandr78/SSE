package com.sasha.survival.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Renderer for the GAZ-24-10. The model uses vanilla block textures, so no external assets are required. */
public class VolgaRenderer extends EntityRenderer<VolgaEntity> {
    private final VolgaModel model;

    public VolgaRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new VolgaModel(VolgaModel.createLayer().bakeRoot());
        this.shadowRadius = 0.9F;
    }

    @Override
    public void render(VolgaEntity entity, float entityYaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        pose.pushPose();
        // Model coordinates are in sixteenths of a block; lift the chassis above the ground.
        pose.translate(0.0D, 1.05D, 0.0D);
        pose.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(180.0F - entityYaw));
        model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTicks, 0.0F, 0.0F);
        model.renderBody(pose, buffers, packedLight, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(entity, entityYaw, partialTicks, pose, buffers, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(VolgaEntity entity) {
        return new ResourceLocation("minecraft", "textures/block/light_gray_concrete.png");
    }
}
