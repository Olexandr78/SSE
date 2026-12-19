package com.sasha.survival.client.renderer;

import com.sasha.survival.SashaMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public final class VolgaRenderLayers {
    public static final ModelLayerLocation VOLGA =
        new ModelLayerLocation(new ResourceLocation(SashaMod.MOD_ID, "volga"), "main");

    private VolgaRenderLayers() {}
}
