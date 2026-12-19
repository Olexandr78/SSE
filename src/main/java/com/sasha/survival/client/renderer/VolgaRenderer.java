package com.sasha.survival.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sasha.survival.SashaMod;
import com.sasha.survival.client.model.VolgaModel;
import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class VolgaRenderer extends EntityRenderer<VolgaEntity> {
    private static final ResourceLocation TEXTURE =
        new ResourceLocation("minecraft", "textures/block/light_gray_concrete.png");
    private final VolgaModel model;

    public VolgaRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new VolgaModel(context.bakeLayer(VolgaRenderLayers.VOLGA));
        shadowRadius = 1.0F;
    }

    @Override
    public void render(VolgaEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 1.45D, 0.0D);
        poseStack.scale(1.0F, -1.0F, -1.0F);
        model.setupAnim(entity, 0, 0, entity.tickCount + partialTicks, 0, 0);
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutout(TEXTURE)),
            packedLight, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(VolgaEntity entity) {
        return TEXTURE;
    }
}
