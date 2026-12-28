package com.example.chainsawmanmod.registry;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.effect.BleedingEffect;
import com.example.chainsawmanmod.effect.ContractEffect;
import com.example.chainsawmanmod.effect.HunterDriveEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ChainsawManMod.MOD_ID);

    public static final RegistryObject<MobEffect> BLEEDING = EFFECTS.register("bleeding", BleedingEffect::new);
    public static final RegistryObject<MobEffect> HUNTER_DRIVE =
            EFFECTS.register("hunter_drive", HunterDriveEffect::new);

    public static final RegistryObject<MobEffect> CONTRACT_RECOIL =
            EFFECTS.register("contract_recoil", ContractEffect::recoil);

    /** Один эффект на каждый контракт: внутри все его модификаторы. */
    public static final Map<DevilContract, RegistryObject<MobEffect>> CONTRACTS = new EnumMap<>(DevilContract.class);

    static {
        for (DevilContract contract : DevilContract.values()) {
            CONTRACTS.put(contract, EFFECTS.register(contract.id(), () -> ContractEffect.of(contract)));
        }
    }

    private ModEffects() {
    }
}
