package com.example.chainsawmanmod.event;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.DevilPetEntity;
import com.example.chainsawmanmod.entity.MasterHunterEntity;
import com.example.chainsawmanmod.registry.ModEntities;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModSetupEvents {
    private ModSetupEvents() {
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.DEVIL_PET.get(), DevilPetEntity.attributes().build());
        event.put(ModEntities.MASTER_HUNTER.get(), MasterHunterEntity.attributes().build());
    }

    @SubscribeEvent
    public static void spawns(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.MASTER_HUNTER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, net.minecraft.world.entity.monster.Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.DEVIL_PET.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
