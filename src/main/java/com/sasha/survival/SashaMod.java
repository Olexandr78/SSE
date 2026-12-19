package com.sasha.survival;

import com.sasha.survival.registry.ModItems;
import com.sasha.survival.registry.ModEntities;
import com.sasha.survival.brewing.ModBrewingRecipes;
import com.sasha.survival.network.ModNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SashaMod.MOD_ID)
public class SashaMod {
    public static final String MOD_ID = "sashasurvival";

    public SashaMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        modBus.addListener(ModBrewingRecipes::register);
        modBus.addListener(ModNetwork::setup);
    }
}
