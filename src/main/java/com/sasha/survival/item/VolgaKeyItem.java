package com.sasha.survival.item;

import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class VolgaKeyItem extends Item {
    public VolgaKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && !player.isPassenger()) {
            VolgaEntity car = new VolgaEntity(level, player.getX(), player.getY(), player.getZ());
            car.setYRot(player.getYRot());
            if (level.addFreshEntity(car)) player.startRiding(car);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
