package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.loot.AddItemLootModifier;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.loot.MasterHunterLootModifier;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ChainsawManMod.MOD_ID);
    public static final RegistryObject<Codec<MasterHunterLootModifier>> MASTER_HUNTER =
            LOOT_MODIFIERS.register("master_hunter", MasterHunterLootModifier.CODEC);

    public static final RegistryObject<Codec<AddItemLootModifier>> ADD_ITEM =
            LOOT_MODIFIERS.register("add_item", AddItemLootModifier.CODEC);

    private ModLootModifiers() {}
}
