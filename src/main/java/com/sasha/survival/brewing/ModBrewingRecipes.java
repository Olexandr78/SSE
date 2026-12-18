package com.sasha.survival.brewing;

import com.sasha.survival.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.NBTIngredient;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Adds SSE ingredients to the vanilla brewing stand.
 * Put a water bottle in one of the bottle slots and an addition in the ingredient slot.
 */
public final class ModBrewingRecipes {
    private ModBrewingRecipes() {}

    public static void register(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            add(ModItems.HEART_ADDITION.get(), Potions.STRONG_HEALING);
            add(ModItems.SPEED_ADDITION.get(), Potions.LONG_SWIFTNESS);
            add(ModItems.PROTECTION_ADDITION.get(), Potions.LONG_TURTLE_MASTER);
            add(ModItems.STRENGTH_ADDITION.get(), Potions.STRONG_STRENGTH);
            add(ModItems.JUMP_ADDITION.get(), Potions.LONG_LEAPING);
            add(ModItems.FIRE_RESISTANCE_ADDITION.get(), Potions.LONG_FIRE_RESISTANCE);
            add(ModItems.NIGHT_VISION_ADDITION.get(), Potions.LONG_NIGHT_VISION);
            add(ModItems.WATER_BREATHING_ADDITION.get(), Potions.LONG_WATER_BREATHING);
            add(ModItems.INVISIBILITY_ADDITION.get(), Potions.LONG_INVISIBILITY);
            add(ModItems.REGENERATION_ADDITION.get(), Potions.STRONG_REGENERATION);
        });
    }

    private static void add(net.minecraft.world.item.Item addition, Potion resultPotion) {
        ItemStack waterBottle = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
        ItemStack result = PotionUtils.setPotion(new ItemStack(Items.POTION), resultPotion);

        // Ingredient.of(ItemStack) ignores NBT in vanilla. Potion type is stored in NBT,
        // so use Forge's NBT-aware ingredient to match only an actual water potion.
        Ingredient waterBottleIngredient = new NBTIngredient(waterBottle) {};
        BrewingRecipeRegistry.addRecipe(waterBottleIngredient, Ingredient.of(addition), result);
    }
}
