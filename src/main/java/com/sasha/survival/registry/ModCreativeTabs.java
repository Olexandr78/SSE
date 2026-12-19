package com.sasha.survival.registry;

import com.sasha.survival.SashaMod;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    public static final CreativeModeTab SSE = new CreativeModeTab(SashaMod.MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.MAGIC_TOKEN.get());
        }
    };

    private ModCreativeTabs() {}
}
