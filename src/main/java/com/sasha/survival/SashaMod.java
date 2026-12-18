package com.sasha.survival;

import com.sasha.survival.registry.ModItems;
import com.sasha.survival.registry.ModBlocks;
import com.sasha.survival.registry.ModBlockEntities;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SashaMod.MOD_ID)
public class SashaMod {
    public static final String MOD_ID = "sashasurvival";
    public SashaMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.TYPES.register(modBus);
    }
}
