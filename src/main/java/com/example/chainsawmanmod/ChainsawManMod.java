package com.example.chainsawmanmod;

import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModEffects;
import com.example.chainsawmanmod.registry.ModEntities;
import com.example.chainsawmanmod.registry.ModItems;
import com.example.chainsawmanmod.registry.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import software.bernie.geckolib.GeckoLib;

@Mod(ChainsawManMod.MOD_ID)
public class ChainsawManMod {
    public static final String MOD_ID = "chainsawmanmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ChainsawManMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        GeckoLib.initialize();
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::creativeTabs);
        ModSounds.SOUNDS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModEffects.EFFECTS.register(modBus);
    }

    private void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.BLOOD_PACK.get());
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
