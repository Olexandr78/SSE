package com.sasha.survival.block;

import com.sasha.survival.registry.ModBlockEntities;
import com.sasha.survival.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;

public class AlchemyTableBlockEntity extends BlockEntity implements Container, MenuProvider {
    private final NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    private int progress = 0;
    private static final int REQUIRED_PROGRESS = 60;

    public AlchemyTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALCHEMY_TABLE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AlchemyTableBlockEntity be) {
        if (level.isClientSide) return;
        ItemStack bottle = be.items.get(0), addition = be.items.get(1), output = be.items.get(3);
        Potion potion = potionFor(addition);
        if (!bottle.isEmpty() && bottle.is(Items.POTION) && PotionUtils.getPotion(bottle) == Potions.WATER
                && !addition.isEmpty() && potion != null
                && (output.isEmpty() || (PotionUtils.getPotion(output) == potion && output.getCount() < output.getMaxStackSize()))) {
            be.progress++;
            if (be.progress >= REQUIRED_PROGRESS) {
                ItemStack result = PotionUtils.setPotion(new ItemStack(Items.POTION), potion);
                if (output.isEmpty()) be.items.set(3, result); else output.grow(1);
                bottle.shrink(1);
                addition.shrink(1);
                be.progress = 0;
                be.setChanged();
            }
        } else if (be.progress != 0) {
            be.progress = 0;
            be.setChanged();
        }
    }

    private static Potion potionFor(ItemStack stack) {
        if (stack.is(ModItems.HEART_ADDITION.get())) return Potions.STRONG_HEALING;
        if (stack.is(ModItems.SPEED_ADDITION.get())) return Potions.LONG_SWIFTNESS;
        if (stack.is(ModItems.PROTECTION_ADDITION.get())) return Potions.STRONG_TURTLE_MASTER;
        if (stack.is(ModItems.STRENGTH_ADDITION.get())) return Potions.STRONG_STRENGTH;
        if (stack.is(ModItems.JUMP_ADDITION.get())) return Potions.LONG_LEAPING;
        if (stack.is(ModItems.FIRE_RESISTANCE_ADDITION.get())) return Potions.LONG_FIRE_RESISTANCE;
        if (stack.is(ModItems.NIGHT_VISION_ADDITION.get())) return Potions.LONG_NIGHT_VISION;
        if (stack.is(ModItems.WATER_BREATHING_ADDITION.get())) return Potions.LONG_WATER_BREATHING;
        if (stack.is(ModItems.INVISIBILITY_ADDITION.get())) return Potions.LONG_INVISIBILITY;
        if (stack.is(ModItems.REGENERATION_ADDITION.get())) return Potions.STRONG_REGENERATION;
        return null;
    }

    @Override public Component getDisplayName() {
        return new TranslatableComponent("container.sashasurvival.alchemy_table");
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return ChestMenu.threeRows(id, inventory, this);
    }

    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() {
        for (ItemStack stack : items) if (!stack.isEmpty()) return false;
        return true;
    }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(items, slot, amount);
        if (!stack.isEmpty()) setChanged();
        return stack;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64.0;
    }
    @Override public void clearContent() {
        for (int i = 0; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
        setChanged();
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        ContainerHelper.loadAllItems(tag, items);
        progress = tag.getInt("Progress");
    }
    @Override public CompoundTag save(CompoundTag tag) {
        super.save(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt("Progress", progress);
        return tag;
    }
}
