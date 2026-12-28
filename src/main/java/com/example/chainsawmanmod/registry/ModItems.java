package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.item.BloodPackItem;
import com.example.chainsawmanmod.item.ContractItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ChainsawManMod.MOD_ID);

    public static final RegistryObject<Item> BLOOD_PACK =
            ITEMS.register("blood_pack", () -> new BloodPackItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> JAM_TOAST = ITEMS.register("jam_toast",
            () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(6).saturationMod(0.6F).build())));

    public static final RegistryObject<Item> FOX_CONTRACT = ITEMS.register("fox_contract",
            () -> new ContractItem(DevilContract.FOX, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> FUTURE_CONTRACT = ITEMS.register("future_contract",
            () -> new ContractItem(DevilContract.FUTURE, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> CURSE_CONTRACT = ITEMS.register("curse_contract",
            () -> new ContractItem(DevilContract.CURSE, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> GHOST_CONTRACT = ITEMS.register("ghost_contract",
            () -> new ContractItem(DevilContract.GHOST, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> DARKNESS_CONTRACT = ITEMS.register("darkness_contract",
            () -> new ContractItem(DevilContract.DARKNESS, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> MASTER_HUNTER_CONTRACT = ITEMS.register("master_hunter_contract",
            () -> new ContractItem(DevilContract.MASTER_HUNTER, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> DEVIL_PET_EGG = ITEMS.register("devil_pet_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DEVIL_PET, 0x3B3552, 0xB8BEC8, new Item.Properties()));

    public static final TagKey<Item> RAW_MEAT =
            ItemTags.create(new ResourceLocation(ChainsawManMod.MOD_ID, "raw_meat"));

    private ModItems() {
    }
}
