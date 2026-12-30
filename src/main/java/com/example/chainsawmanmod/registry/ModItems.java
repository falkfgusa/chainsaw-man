package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.item.WarWeaponItem;
import com.example.chainsawmanmod.item.BureauGuideItem;
import net.minecraft.world.item.Tiers;

import com.example.chainsawmanmod.item.AngelSpearItem;

import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.item.HybridTriggerItem;
import com.example.chainsawmanmod.item.BloodPurificationItem;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.item.BloodPackItem;
import com.example.chainsawmanmod.item.ContractItem;
import com.example.chainsawmanmod.item.HunterKnifeItem;
import com.example.chainsawmanmod.item.VeteranFlaskItem;
import com.example.chainsawmanmod.armor.BureauArmorItem;
import com.example.chainsawmanmod.armor.BureauArmorMaterial;
import net.minecraft.world.item.ArmorItem;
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

    public static final RegistryObject<Item> ANGEL_CONTRACT = ITEMS.register("angel_contract",
            () -> new ContractItem(DevilContract.ANGEL, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> FALLING_CONTRACT = ITEMS.register("falling_contract",
            () -> new ContractItem(DevilContract.FALLING, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> WAR_SHARD = ITEMS.register("war_shard",
            () -> new HybridTriggerItem(HybridType.WAR, false, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BUREAU_GUIDE = ITEMS.register("bureau_guide",
            () -> new BureauGuideItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> WAR_CLUB = ITEMS.register("war_club",
            () -> new WarWeaponItem(1, Tiers.STONE, 4, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> WAR_SPEAR = ITEMS.register("war_spear",
            () -> new WarWeaponItem(2, Tiers.IRON, 5, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> WAR_GREATSWORD = ITEMS.register("war_greatsword",
            () -> new WarWeaponItem(3, Tiers.DIAMOND, 7, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> APOCALYPSE_BLADE = ITEMS.register("apocalypse_blade",
            () -> new WarWeaponItem(4, Tiers.NETHERITE, 9, -2.6F, new Item.Properties()));

    public static final RegistryObject<Item> ANGEL_SPEAR = ITEMS.register("angel_spear",
            () -> new AngelSpearItem(new Item.Properties()));

    public static final RegistryObject<Item> DEVIL_PET_EGG = ITEMS.register("devil_pet_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DEVIL_PET, 0x3B3552, 0xB8BEC8, new Item.Properties()));

    public static final RegistryObject<Item> HUNTER_KNIFE = ITEMS.register("hunter_knife", HunterKnifeItem::new);
    public static final RegistryObject<Item> VETERAN_FLASK = ITEMS.register("veteran_flask", VeteranFlaskItem::new);
    private static final BureauArmorMaterial BUREAU = new BureauArmorMaterial();
    public static final RegistryObject<Item> BUREAU_HELMET = ITEMS.register("bureau_helmet", () -> new BureauArmorItem(BUREAU, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> BUREAU_CHESTPLATE = ITEMS.register("bureau_chestplate", () -> new BureauArmorItem(BUREAU, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> BUREAU_LEGGINGS = ITEMS.register("bureau_leggings", () -> new BureauArmorItem(BUREAU, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> BUREAU_BOOTS = ITEMS.register("bureau_boots", () -> new BureauArmorItem(BUREAU, ArmorItem.Type.BOOTS, new Item.Properties()));

    public static final RegistryObject<Item> MASTER_HUNTER_EGG = ITEMS.register("master_hunter_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.MASTER_HUNTER, 0x242326, 0xA6A6A6, new Item.Properties()));

    public static final RegistryObject<Item> GRENADE_PIN = ITEMS.register("grenade_pin",
            () -> new HybridTriggerItem(HybridType.BOMB, true, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ANCIENT_BOLT = ITEMS.register("ancient_bolt",
            () -> new HybridTriggerItem(HybridType.CROSSBOW, false, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BROKEN_KATANA = ITEMS.register("broken_katana",
            () -> new HybridTriggerItem(HybridType.KATANA, true, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BLOOD_HORN = ITEMS.register("blood_horn",
            () -> new HybridTriggerItem(HybridType.BLOOD, false, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ABYSS_DOOR_KEY = ITEMS.register("abyss_door_key",
            () -> new com.example.chainsawmanmod.item.AbyssDoorKeyItem(
                    new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> BLOOD_PURIFICATION = ITEMS.register("blood_purification",
            () -> new BloodPurificationItem(new Item.Properties().stacksTo(1)));

    public static final TagKey<Item> RAW_MEAT =
            ItemTags.create(new ResourceLocation(ChainsawManMod.MOD_ID, "raw_meat"));

    private ModItems() {
    }
}
