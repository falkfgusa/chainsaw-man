package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.BloodOrbEntity;
import com.example.chainsawmanmod.entity.DevilPetEntity;
import com.example.chainsawmanmod.entity.FoxMawEntity;
import com.example.chainsawmanmod.entity.MasterHunterEntity;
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

    public static final RegistryObject<EntityType<DevilPetEntity>> DEVIL_PET = ENTITIES.register("devil_pet",
            () -> EntityType.Builder.<DevilPetEntity>of(DevilPetEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 0.6F).clientTrackingRange(8)
                    .build("devil_pet"));

    public static final RegistryObject<EntityType<FoxMawEntity>> FOX_MAW = ENTITIES.register("fox_maw",
            () -> EntityType.Builder.<FoxMawEntity>of(FoxMawEntity::new, MobCategory.MISC)
                    .sized(3.0F, 3.0F).clientTrackingRange(8).updateInterval(2).noSave()
                    .build("fox_maw"));

    public static final RegistryObject<EntityType<MasterHunterEntity>> MASTER_HUNTER = ENTITIES.register("master_hunter",
            () -> EntityType.Builder.of(MasterHunterEntity::new, MobCategory.MONSTER).sized(.65F, 1.95F).clientTrackingRange(10).build("master_hunter"));

    private ModEntities() {
    }
}
