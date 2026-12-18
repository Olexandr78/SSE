package com.sasha.survival.events;
import com.sasha.survival.SashaMod;
import com.sasha.survival.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SashaMod.MOD_ID)
public final class ModEvents {
    private ModEvents() {}
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity.level.isClientSide || entity instanceof Player) return;
        if (entity.getRandom().nextFloat() < 0.08F) {
            event.getDrops().add(new ItemEntity(entity.level, entity.getX(), entity.getY(), entity.getZ(),
                new ItemStack(ModItems.MOB_HEART.get())));
        }
    }
}
