package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.ChainsawManMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ChainsawManMod.MOD_ID);

    public static final RegistryObject<SoundEvent> STARTER_PULL = register("starter_pull");
    public static final RegistryObject<SoundEvent> ENGINE_REV = register("engine_rev");
    public static final RegistryObject<SoundEvent> ENGINE_IDLE = register("engine_idle");

    public static final RegistryObject<SoundEvent> DASH = register("dash");
    public static final RegistryObject<SoundEvent> CHAIN_SHOT = register("chain_shot");
    public static final RegistryObject<SoundEvent> FOX_ROAR = register("fox_roar");
    public static final RegistryObject<SoundEvent> FOX_BITE = register("fox_bite");
    public static final RegistryObject<SoundEvent> HEARTBEAT = register("heartbeat");

    private ModSounds() {
    }

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(ChainsawManMod.MOD_ID, name)));
    }
}
