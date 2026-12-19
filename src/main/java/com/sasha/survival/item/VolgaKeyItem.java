package com.sasha.survival.item;

import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class VolgaKeyItem extends Item {
    public VolgaKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.getCooldowns().isOnCooldown(this) && !player.isPassenger()) {
            if (!level.isClientSide) {
                // Spawn in front of the player, not inside their hitbox.
                Vec3 look = player.getLookAngle();
                double spawnX = player.getX() + look.x * 2.2D;
                double spawnZ = player.getZ() + look.z * 2.2D;
                VolgaEntity car = new VolgaEntity(level, spawnX, player.getY(), spawnZ);
                car.setYRot(player.getYRot());
                if (level.addFreshEntity(car)) {
                    player.startRiding(car);
                    player.getCooldowns().addCooldown(this, 20);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
