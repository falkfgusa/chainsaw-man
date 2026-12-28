package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.menu.ContractMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ChainsawManMod.MOD_ID);

    public static final RegistryObject<MenuType<ContractMenu>> CONTRACTS = MENUS.register("contracts",
            () -> IForgeMenuType.create((id, inventory, buffer) -> new ContractMenu(id, inventory)));

    private ModMenus() {
    }
}
