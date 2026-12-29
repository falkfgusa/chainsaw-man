package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.item.AngelSpearItem;

import com.example.chainsawmanmod.ChainsawManMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ChainsawManMod.MOD_ID);

    /** Показывает все предметы из ModItems, новые добавятся сами. */
    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + ChainsawManMod.MOD_ID))
                    .icon(() -> new ItemStack(ModItems.BLOOD_PACK.get()))
                    .displayItems((parameters, output) ->
                            ModItems.ITEMS.getEntries().stream()
                            .filter(item -> !(item.get() instanceof AngelSpearItem)) // временное оружие
                            .forEach(item -> output.accept(item.get())))
                    .build());

    private ModTabs() {
    }
}
