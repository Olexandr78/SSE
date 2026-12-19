package com.sasha.survival.registry;

import com.sasha.survival.SashaMod;
import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fmllegacy.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(ForgeRegistries.ENTITIES, SashaMod.MOD_ID);

    public static final RegistryObject<EntityType<VolgaEntity>> VOLGA = ENTITIES.register("volga",
        () -> EntityType.Builder.<VolgaEntity>of(VolgaEntity::new, MobCategory.MISC)
            .sized(2.15F, 1.55F).clientTrackingRange(10).updateInterval(1)
            .build(SashaMod.MOD_ID + ":volga"));

    private ModEntities() {}
}
