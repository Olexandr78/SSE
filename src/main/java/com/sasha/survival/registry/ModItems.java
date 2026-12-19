package com.sasha.survival.registry;

import com.sasha.survival.SashaMod;
import com.sasha.survival.item.VolgaKeyItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fmllegacy.RegistryObject;

public final class ModItems {
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,SashaMod.MOD_ID);
 private static Item.Properties basic(){return new Item.Properties().tab(ModCreativeTabs.SSE);}
 private static Item.Properties food(int n,float s){return new Item.Properties().tab(ModCreativeTabs.SSE).food(new FoodProperties.Builder().nutrition(n).saturationMod(s).build());}
 public static final RegistryObject<Item> SALT=ITEMS.register("salt",()->new Item(basic()));
 public static final RegistryObject<Item> RICE=ITEMS.register("rice",()->new Item(food(2,.2F)));
 public static final RegistryObject<Item> CUCUMBER=ITEMS.register("cucumber",()->new Item(food(2,.3F)));
 public static final RegistryObject<Item> CHEESE=ITEMS.register("cheese",()->new Item(food(4,.5F)));
 public static final RegistryObject<Item> DOUGH=ITEMS.register("dough",()->new Item(basic()));
 public static final RegistryObject<Item> MASH=ITEMS.register("mash",()->new Item(basic()));
 public static final RegistryObject<Item> PEELED_POTATO=ITEMS.register("peeled_potato",()->new Item(basic()));
 public static final RegistryObject<Item> SAUSAGE=ITEMS.register("sausage",()->new Item(food(5,.6F)));
 public static final RegistryObject<Item> FRIES=ITEMS.register("fries",()->new Item(food(6,.6F)));
 public static final RegistryObject<Item> PIZZA_SLICE=ITEMS.register("pizza_slice",()->new Item(food(7,.7F)));
 public static final RegistryObject<Item> MAGIC_TOKEN=ITEMS.register("magic_token",()->new Item(basic()));
 public static final RegistryObject<Item> MOB_HEART=ITEMS.register("mob_heart",()->new Item(basic()));
 public static final RegistryObject<Item> EMPTY_BASE=ITEMS.register("empty_base",()->new Item(basic()));
 public static final RegistryObject<Item> HEART_ADDITION=ITEMS.register("heart_addition",()->new Item(basic()));
 public static final RegistryObject<Item> WHEAT=ITEMS.register("wheat",()->new Item(food(2,0.2F)));
 public static final RegistryObject<Item> CARROT=ITEMS.register("carrot",()->new Item(food(3,0.4F)));
 public static final RegistryObject<Item> BEET=ITEMS.register("beet",()->new Item(food(3,0.4F)));
 public static final RegistryObject<Item> TOMATO=ITEMS.register("tomato",()->new Item(food(3,0.4F)));
 public static final RegistryObject<Item> CORN=ITEMS.register("corn",()->new Item(food(3,0.4F)));
 public static final RegistryObject<Item> ONION=ITEMS.register("onion",()->new Item(food(2,0.3F)));
 public static final RegistryObject<Item> GARLIC=ITEMS.register("garlic",()->new Item(food(1,0.2F)));
 public static final RegistryObject<Item> CREAM=ITEMS.register("cream",()->new Item(food(3,0.4F)));
 public static final RegistryObject<Item> SOUR_CREAM=ITEMS.register("sour_cream",()->new Item(food(3,0.4F)));
 public static final RegistryObject<Item> BUTTER=ITEMS.register("butter",()->new Item(food(3,0.4F)));
 public static final RegistryObject<Item> COTTAGE_CHEESE=ITEMS.register("cottage_cheese",()->new Item(food(4,0.5F)));
 public static final RegistryObject<Item> SALAMI=ITEMS.register("salami",()->new Item(food(5,0.6F)));
 public static final RegistryObject<Item> BACON=ITEMS.register("bacon",()->new Item(food(5,0.6F)));
 public static final RegistryObject<Item> MINCED_MEAT=ITEMS.register("minced_meat",()->new Item(food(2,0.3F)));
 public static final RegistryObject<Item> HAM=ITEMS.register("ham",()->new Item(food(6,0.7F)));
 public static final RegistryObject<Item> CUTLET=ITEMS.register("cutlet",()->new Item(food(7,0.8F)));
 public static final RegistryObject<Item> DUMPLINGS=ITEMS.register("dumplings",()->new Item(food(8,0.8F)));
 public static final RegistryObject<Item> BORSCHT=ITEMS.register("borscht",()->new Item(food(8,0.8F)));
 public static final RegistryObject<Item> SOUP=ITEMS.register("soup",()->new Item(food(6,0.7F)));
 public static final RegistryObject<Item> OMELET=ITEMS.register("omelet",()->new Item(food(6,0.7F)));
 public static final RegistryObject<Item> PASTA=ITEMS.register("pasta",()->new Item(food(7,0.7F)));
 public static final RegistryObject<Item> SANDWICH=ITEMS.register("sandwich",()->new Item(food(7,0.7F)));
 public static final RegistryObject<Item> SYRNIKI=ITEMS.register("syrniki",()->new Item(food(7,0.8F)));
 public static final RegistryObject<Item> PIE=ITEMS.register("pie",()->new Item(food(8,0.8F)));
 public static final RegistryObject<Item> PANCAKE=ITEMS.register("pancake",()->new Item(food(5,0.6F)));
 public static final RegistryObject<Item> SALAD=ITEMS.register("salad",()->new Item(food(5,0.6F)));
 public static final RegistryObject<Item> BURGER=ITEMS.register("burger",()->new Item(food(9,0.9F)));
 public static final RegistryObject<Item> HOT_DOG=ITEMS.register("hot_dog",()->new Item(food(7,0.8F)));
 public static final RegistryObject<Item> CHOPPED_VEGETABLES=ITEMS.register("chopped_vegetables",()->new Item(basic()));
 public static final RegistryObject<Item> CHEESE_MASS=ITEMS.register("cheese_mass",()->new Item(basic()));
 public static final RegistryObject<Item> SPEED_ADDITION=ITEMS.register("speed_addition",()->new Item(basic()));
 public static final RegistryObject<Item> PROTECTION_ADDITION=ITEMS.register("protection_addition",()->new Item(basic()));
 public static final RegistryObject<Item> STRENGTH_ADDITION=ITEMS.register("strength_addition",()->new Item(basic()));
 public static final RegistryObject<Item> JUMP_ADDITION=ITEMS.register("jump_addition",()->new Item(basic()));
 public static final RegistryObject<Item> FIRE_RESISTANCE_ADDITION=ITEMS.register("fire_resistance_addition",()->new Item(basic()));
 public static final RegistryObject<Item> NIGHT_VISION_ADDITION=ITEMS.register("night_vision_addition",()->new Item(basic()));
 public static final RegistryObject<Item> WATER_BREATHING_ADDITION=ITEMS.register("water_breathing_addition",()->new Item(basic()));
 public static final RegistryObject<Item> INVISIBILITY_ADDITION=ITEMS.register("invisibility_addition",()->new Item(basic()));
 public static final RegistryObject<Item> REGENERATION_ADDITION=ITEMS.register("regeneration_addition",()->new Item(basic()));
 public static final RegistryObject<Item> VOLGA_KEY=ITEMS.register("volga_key",()->new VolgaKeyItem(basic()));
 public static final RegistryObject<Item> DESTRUCTION_HELMET=ITEMS.register("destruction_helmet",()->new ArmorItem(ModArmorMaterials.DESTRUCTION,EquipmentSlot.HEAD,basic()));
 private ModItems(){}
}
