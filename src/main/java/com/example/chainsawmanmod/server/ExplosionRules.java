package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ModConfigs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.example.chainsawmanmod.ChainsawManMod;

/** Разрушение блоков спецприёмами: только если разрешено конфигом. Урон сущностям уже нанесён самим приёмом. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ExplosionRules {
    private static boolean breaking;

    private ExplosionRules() {
    }

    static void breakBlocks(ServerPlayer player, Vec3 center, float power) {
        if (!ModConfigs.BLOCK_EXPLOSIONS.get() || !player.mayBuild()) {
            return;
        }
        breaking = true;
        try {
            player.level().explode(player, center.x, center.y, center.z, power, Level.ExplosionInteraction.BLOCK);
        } finally {
            breaking = false;
        }
    }

    @SubscribeEvent
    public static void detonate(ExplosionEvent.Detonate event) {
        if (breaking) {
            event.getAffectedEntities().clear();
        }
    }
}
