package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.network.AbilityHudPacket;
import com.example.chainsawmanmod.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import java.util.Map;
import java.util.WeakHashMap;

/** Читает метки КД способностей и отправляет владельцу для HUD. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HudSync {
    private static final Map<ServerPlayer, AbilityHudPacket> SENT = new WeakHashMap<>();

    private HudSync() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 2 != 0) {
            return;
        }
        HybridType type = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::getHybridType).orElse(HybridType.NONE);
        // Длительности совпадают с КД в обработчиках способностей
        AbilityHudPacket packet = switch (type) {
            case CHAINSAW -> new AbilityHudPacket(left(player, "_vortex", 60), left(player, "_grapple", 30), -1);
            case BOMB -> new AbilityHudPacket(left(player, "_bomb_flight", 10), left(player, "_bomb_snipe", 60), -1);
            case CROSSBOW -> new AbilityHudPacket(left(player, "_barrage", 10), left(player, "_blitz", 80), -1);
            case KATANA -> new AbilityHudPacket(left(player, "_iaido", 20),
                    KatanaHandler.nextCharge(player), KatanaHandler.charges(player));
            case WAR -> new AbilityHudPacket(0, left(player, "_war_volley", 100), -1);
            case BLOOD -> new AbilityHudPacket(left(player, "_blood_hammer", BloodHandler.HAMMER_COOLDOWN),
                    left(player, "_blood_rain", BloodHandler.RAIN_COOLDOWN), -1);
            default -> new AbilityHudPacket(0, 0, -1);
        };
        if (!packet.equals(SENT.put(player, packet))) {
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
        }
    }

    private static int left(ServerPlayer player, String suffix, int cooldown) {
        long last = player.getPersistentData().getLong(ChainsawManMod.MOD_ID + suffix);
        long passed = player.level().getGameTime() - last;
        return last > 0 && passed >= 0 && passed < cooldown ? (int) (cooldown - passed) : 0;
    }
}
