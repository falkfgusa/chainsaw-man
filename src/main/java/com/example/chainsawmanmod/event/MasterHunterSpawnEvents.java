package com.example.chainsawmanmod.event;
import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.registry.ModEntities;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=ChainsawManMod.MOD_ID)
public final class MasterHunterSpawnEvents {
 @SubscribeEvent public static void addSpawn(BiomeLoadingEvent event){String name=event.getName()==null?"":event.getName().toString(); if(name.contains("forest")||name.contains("taiga")) event.getSpawns().addSpawn(MobCategory.MONSTER,new MobSpawnSettings.SpawnerData(ModEntities.MASTER_HUNTER.get(),1,1,1));}
 private MasterHunterSpawnEvents(){}
}
