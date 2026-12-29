package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.network.SyncDevilDataPacket;
import com.example.chainsawmanmod.client.anim.DevilAnimation;
import com.example.chainsawmanmod.client.anim.DevilAnimations;
import com.example.chainsawmanmod.network.EffectPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;

public final class ClientPacketHandler {
    private ClientPacketHandler() {
    }

    public static void handleEffect(EffectPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        if (packet.type() == EffectPacket.Type.CHAIN_START) {
            ChainRenderer.start(packet.playerId(), packet.targetId(), packet.anchor());
        } else if (packet.type() == EffectPacket.Type.CHAIN_STOP) {
            ChainRenderer.stop(packet.playerId());
        }
        if (!(mc.level.getEntity(packet.playerId()) instanceof AbstractClientPlayer player)) {
            return;
        }
        DevilAnimation animation = DevilAnimations.get(player);
        if (animation == null) {
            return;
        }
        switch (packet.type()) {
            case SLASH -> animation.slash();
            case VORTEX_START -> animation.vortex(true);
            case VORTEX_STOP -> animation.vortex(false);
            case CHAIN_START -> animation.chain(true);
            case CHAIN_STOP -> animation.chain(false);
            case FLIGHT_START -> animation.flight(true);
            case FLIGHT_STOP -> animation.flight(false);
            case BARRAGE_START -> animation.barrage(true);
            case BARRAGE_STOP -> animation.barrage(false);
            case STANCE_START -> animation.stance(true);
            case STANCE_STOP -> animation.stance(false);
            case SPIN -> animation.ring();
            case VOLLEY_START -> animation.blades(6);
            case VOLLEY_SHOT -> animation.blades(animation.blades() - 1);
            case VOLLEY_STOP -> animation.blades(0);
            case BLITZ -> animation.lunge(12);
            case IAIDO -> animation.iaido();
        }
    }

    public static void handleSync(SyncDevilDataPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(packet.entityId()) instanceof Player player) {
            player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                    .ifPresent(data -> data.deserializeNBT(packet.data()));
        }
    }
}
