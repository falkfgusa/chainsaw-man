package com.example.chainsawmanmod.event;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilDataProvider;
import com.example.chainsawmanmod.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerDataEvents {
    private static final ResourceLocation DATA_ID =
            new ResourceLocation(ChainsawManMod.MOD_ID, "devil_data");
    private static final int BLOOD_AFTER_DEATH = 50;

    private PlayerDataEvents() {
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            PlayerDevilDataProvider provider = new PlayerDevilDataProvider();
            event.addCapability(DATA_ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    /** Переносит данные при смерти и возвращении из Края. */
    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();
        original.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(oldData ->
                event.getEntity().getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(newData -> {
                    newData.copyFrom(oldData);
                    if (event.isWasDeath()) {
                        newData.setTransformed(false);
                        newData.setBlood(BLOOD_AFTER_DEATH);
                        newData.clearTimers();
                    }
                }));
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.getEntity());
    }

    /** Другим игрокам нужны данные, чтобы видеть форму (этап 2). */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            ModNetwork.syncTo(target, viewer);
        }
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            ModNetwork.sync(serverPlayer);
        }
    }
}
