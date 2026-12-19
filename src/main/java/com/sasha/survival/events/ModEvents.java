package com.sasha.survival.events;

import com.sasha.survival.SashaMod;
import com.sasha.survival.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SashaMod.MOD_ID)
public final class ModEvents {
    private static final String IMPACT_COOLDOWN = "sashasurvival_destruction_impact_tick";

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

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level.isClientSide || !player.isFallFlying()) return;
        if (!player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.DESTRUCTION_HELMET.get())) return;

        double speedSqr = player.getDeltaMovement().lengthSqr();
        if (speedSqr < 2.25D || !(player.horizontalCollision || player.verticalCollision || player.isOnGround())) return;

        long now = player.level.getGameTime();
        if (player.getPersistentData().getLong(IMPACT_COOLDOWN) > now) return;
        player.getPersistentData().putLong(IMPACT_COOLDOWN, now + 40L);

        // Vanilla TNT uses power 4.0; power 12.0 is three times that strength.
        player.level.explode(player, player.getX(), player.getY(), player.getZ(),
            12.0F, false, Explosion.BlockInteraction.DESTROY);
    }
}
