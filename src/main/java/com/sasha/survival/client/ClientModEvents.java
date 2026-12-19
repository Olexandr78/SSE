package com.sasha.survival.client;

import com.sasha.survival.SashaMod;
import com.sasha.survival.client.model.VolgaModel;
import com.sasha.survival.client.renderer.VolgaRenderLayers;
import com.sasha.survival.client.renderer.VolgaRenderer;
import com.sasha.survival.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SashaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(VolgaRenderLayers.VOLGA, VolgaModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.VOLGA.get(), VolgaRenderer::new);
    }
}
