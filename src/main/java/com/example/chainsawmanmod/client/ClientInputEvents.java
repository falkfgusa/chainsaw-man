package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.DevilAction;
import com.example.chainsawmanmod.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientInputEvents {
    private ClientInputEvents() {
    }

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null) {
            return;
        }
        send(ModKeyMappings.TRANSFORM, DevilAction.TRANSFORM);
        send(ModKeyMappings.DASH, DevilAction.DASH);
        send(ModKeyMappings.GRAPPLE, DevilAction.GRAPPLE);
        send(ModKeyMappings.FOX, DevilAction.FOX_CONTRACT);
    }

    /** ЛКМ не по существу: удар веером. Попадания по существам сервер видит сам. */
    @SubscribeEvent
    public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isAttack() || mc.player == null || mc.hitResult == null
                || mc.hitResult.getType() == HitResult.Type.ENTITY) {
            return;
        }
        if (mc.player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::isTransformed).orElse(false)) {
            ModNetwork.sendAction(DevilAction.SLASH);
        }
    }

    private static void send(KeyMapping key, DevilAction action) {
        while (key.consumeClick()) {
            ModNetwork.sendAction(action);
        }
    }
}
