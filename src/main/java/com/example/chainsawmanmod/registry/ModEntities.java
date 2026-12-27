package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.BloodOrbEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ChainsawManMod.MOD_ID);

    public static final RegistryObject<EntityType<BloodOrbEntity>> BLOOD_ORB = ENTITIES.register("blood_orb",
            () -> EntityType.Builder.<BloodOrbEntity>of(BloodOrbEntity::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F).clientTrackingRange(6).updateInterval(1).noSave()
                    .build("blood_orb"));

    private ModEntities() {
    }
}
