package com.sasha.survival.registry;
import com.sasha.survival.SashaMod;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SashaMod.MOD_ID);
    private static Item.Properties basic() { return new Item.Properties().tab(net.minecraft.world.item.CreativeModeTab.TAB_MISC); }
    private static Item.Properties food(int nutrition, float saturation) {
        return new Item.Properties().tab(net.minecraft.world.item.CreativeModeTab.TAB_FOOD)
            .food(new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation).build());
    }
    public static final RegistryObject<Item> SALT = ITEMS.register("salt", () -> new Item(basic()));
    public static final RegistryObject<Item> RICE = ITEMS.register("rice", () -> new Item(basic()));
    public static final RegistryObject<Item> CUCUMBER = ITEMS.register("cucumber", () -> new Item(food(2, 0.3F)));
    public static final RegistryObject<Item> CHEESE = ITEMS.register("cheese", () -> new Item(food(4, 0.5F)));
    public static final RegistryObject<Item> DOUGH = ITEMS.register("dough", () -> new Item(basic()));
    public static final RegistryObject<Item> MASH = ITEMS.register("mash", () -> new Item(basic()));
    public static final RegistryObject<Item> PEELED_POTATO = ITEMS.register("peeled_potato", () -> new Item(basic()));
    public static final RegistryObject<Item> SAUSAGE = ITEMS.register("sausage", () -> new Item(food(5, 0.6F)));
    public static final RegistryObject<Item> FRIES = ITEMS.register("fries", () -> new Item(food(6, 0.6F)));
    public static final RegistryObject<Item> PIZZA_SLICE = ITEMS.register("pizza_slice", () -> new Item(food(7, 0.7F)));
    public static final RegistryObject<Item> MAGIC_TOKEN = ITEMS.register("magic_token", () -> new Item(basic()));
    public static final RegistryObject<Item> MOB_HEART = ITEMS.register("mob_heart", () -> new Item(basic()));
    public static final RegistryObject<Item> EMPTY_BASE = ITEMS.register("empty_base", () -> new Item(basic()));
    public static final RegistryObject<Item> HEART_ADDITION = ITEMS.register("heart_addition", () -> new Item(basic()));
    private ModItems() {}
}
