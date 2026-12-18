package com.sasha.survival.registry;

import com.sasha.survival.SashaMod;
import com.sasha.survival.block.AlchemyTableBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fmllegacy.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, SashaMod.MOD_ID);
    public static final RegistryObject<Block> ALCHEMY_TABLE = BLOCKS.register("alchemy_table",
        () -> new AlchemyTableBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sound(SoundType.WOOD)));
    public static final RegistryObject<Item> ALCHEMY_TABLE_ITEM = ModItems.ITEMS.register("alchemy_table",
        () -> new BlockItem(ALCHEMY_TABLE.get(), new Item.Properties().tab(net.minecraft.world.item.CreativeModeTab.TAB_DECORATIONS)));
    private ModBlocks() {}
}
