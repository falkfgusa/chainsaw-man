package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.world.AbyssDoorFeature;
import com.example.chainsawmanmod.world.AstronautStatueFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, ChainsawManMod.MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> ABYSS_DOOR =
            FEATURES.register("abyss_door", AbyssDoorFeature::new);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> ASTRONAUT_STATUE =
            FEATURES.register("astronaut_statue", AstronautStatueFeature::new);

    private ModFeatures() {}
}
