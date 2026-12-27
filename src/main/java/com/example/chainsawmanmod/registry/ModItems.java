package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.item.BloodPackItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ChainsawManMod.MOD_ID);

    public static final RegistryObject<Item> BLOOD_PACK =
            ITEMS.register("blood_pack", () -> new BloodPackItem(new Item.Properties().stacksTo(16)));

    private ModItems() {
    }
}
