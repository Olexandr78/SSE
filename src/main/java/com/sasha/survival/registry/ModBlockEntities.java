package com.sasha.survival.registry;

import com.sasha.survival.SashaMod;
import com.sasha.survival.block.AlchemyTableBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fmllegacy.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITIES, SashaMod.MOD_ID);
    public static final RegistryObject<BlockEntityType<AlchemyTableBlockEntity>> ALCHEMY_TABLE =
        TYPES.register("alchemy_table", () -> BlockEntityType.Builder.of(AlchemyTableBlockEntity::new, ModBlocks.ALCHEMY_TABLE.get()).build(null));
    private ModBlockEntities() {}
}
