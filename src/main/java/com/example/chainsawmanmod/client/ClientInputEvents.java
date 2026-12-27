package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.network.DevilAction;
import com.example.chainsawmanmod.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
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

    private static void send(KeyMapping key, DevilAction action) {
        while (key.consumeClick()) {
            ModNetwork.sendAction(action);
        }
    }
}
