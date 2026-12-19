package com.sasha.survival.events;

import com.sasha.survival.SashaMod;
import com.sasha.survival.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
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
    private static final String WAS_FALL_FLYING = "sashasurvival_destruction_was_fall_flying";
    private static final String LAST_FLIGHT_SPEED_SQR = "sashasurvival_destruction_last_speed_sqr";
    private static final double MIN_IMPACT_SPEED_SQR = 2.25D;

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
        if (player.level.isClientSide) return;

        boolean wearingHelmet = player.getItemBySlot(EquipmentSlot.HEAD)
            .is(ModItems.DESTRUCTION_HELMET.get());
        if (!wearingHelmet) {
            player.getPersistentData().putBoolean(WAS_FALL_FLYING, false);
            player.getPersistentData().putDouble(LAST_FLIGHT_SPEED_SQR, 0.0D);
            return;
        }

        // Save the speed while the player is still gliding. Minecraft may cancel
        // fall-flying immediately on impact, before the tick event is processed.
        boolean wasFlying = player.getPersistentData().getBoolean(WAS_FALL_FLYING);
        double previousSpeedSqr = player.getPersistentData().getDouble(LAST_FLIGHT_SPEED_SQR);
        boolean flyingNow = player.isFallFlying();
        double currentSpeedSqr = player.getDeltaMovement().lengthSqr();

        boolean collision = player.horizontalCollision || player.verticalCollision || player.isOnGround();
        boolean impactDuringFlight = flyingNow && collision && currentSpeedSqr >= MIN_IMPACT_SPEED_SQR;
        boolean flightJustEndedOnImpact = wasFlying && !flyingNow && collision
            && previousSpeedSqr >= MIN_IMPACT_SPEED_SQR;

        player.getPersistentData().putBoolean(WAS_FALL_FLYING, flyingNow);
        if (flyingNow) {
            player.getPersistentData().putDouble(LAST_FLIGHT_SPEED_SQR, currentSpeedSqr);
        } else {
            player.getPersistentData().putDouble(LAST_FLIGHT_SPEED_SQR, 0.0D);
        }

        if (!impactDuringFlight && !flightJustEndedOnImpact) return;

        long now = player.level.getGameTime();
        if (player.getPersistentData().getLong(IMPACT_COOLDOWN) > now) return;
        player.getPersistentData().putLong(IMPACT_COOLDOWN, now + 40L);

        // Vanilla TNT power is 4.0; 12.0 is three times the explosion power.
        player.level.explode(player, player.getX(), player.getY(), player.getZ(),
            12.0F, false, Explosion.BlockInteraction.DESTROY);
        player.getPersistentData().putBoolean(WAS_FALL_FLYING, false);
        player.getPersistentData().putDouble(LAST_FLIGHT_SPEED_SQR, 0.0D);
    }
}
