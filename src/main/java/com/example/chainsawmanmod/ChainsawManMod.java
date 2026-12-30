package com.example.chainsawmanmod;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModEffects;
import com.example.chainsawmanmod.registry.ModEntities;
import com.example.chainsawmanmod.registry.ModItems;
import com.example.chainsawmanmod.registry.ModLootModifiers;
import com.example.chainsawmanmod.registry.ModMenus;
import com.example.chainsawmanmod.registry.ModSounds;
import com.example.chainsawmanmod.registry.ModTabs;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ChainsawManMod.MOD_ID)
public class ChainsawManMod {
    public static final String MOD_ID = "chainsawmanmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ChainsawManMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        modBus.addListener(this::commonSetup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModConfigs.SPEC);
        ModSounds.SOUNDS.register(modBus);
        com.example.chainsawmanmod.registry.ModFeatures.FEATURES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModTabs.TABS.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModLootModifiers.LOOT_MODIFIERS.register(modBus);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
