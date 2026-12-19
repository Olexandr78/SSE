package com.sasha.survival.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class VolgaRenderer extends EntityRenderer<VolgaEntity> {
    private final VolgaModel model;

    public VolgaRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new VolgaModel(VolgaModel.createLayer().bakeRoot());
        this.shadowRadius = 1.1F;
    }

    @Override
    public void render(VolgaEntity entity, float entityYaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        pose.pushPose();
        // EntityModel geometry is authored in 16-pixel model units, not blocks.
        // Flip model Y so the tyres sit on the entity's ground position.
        pose.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(180.0F - entityYaw));
        pose.scale(1.0F / 16.0F, -1.0F / 16.0F, 1.0F / 16.0F);

        model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTicks, 0.0F, 0.0F);
        model.renderCar(pose, buffers, packedLight, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(entity, entityYaw, partialTicks, pose, buffers, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(VolgaEntity entity) {
        return new ResourceLocation("minecraft", "textures/block/red_concrete.png");
    }
}
