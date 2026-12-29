package com.example.chainsawmanmod.server;

import net.minecraft.world.effect.MobEffects;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.advancement.ModAdvancements;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.menu.ContractMenu;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkHooks;

/**
 * Каждый тик приводит эффекты в соответствие со слотами. Поэтому GUI, команда,
 * смерть и /effect clear обрабатываются в одном месте.
 */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ContractSlotHandler {
    private static final int MAX_RECOIL_HP = 10; // чтобы перебор свитков не убивал

    private ContractSlotHandler() {
    }

    public static void open(ServerPlayer player) {
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (id, inventory, p) -> new ContractMenu(id, inventory),
                Component.translatable("container." + ChainsawManMod.MOD_ID + ".contracts")));
    }

    /** По ТЗ — сообщение в чат, а не над хотбаром. */
    public static void denyHybrid(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("message." + ChainsawManMod.MOD_ID + ".hybrid_contract"));
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.player.isAlive()) {
            return;
        }
        event.player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
            data.tickTimers(); // клиент считает сам, для индикаторов
            if (event.player instanceof ServerPlayer player) {
                update(player, data);
            }
        });
    }

    private static void update(ServerPlayer player, PlayerDevilData data) {
        boolean changed = false;
        if (data.isHybrid()) {
            for (int i = 0; i < PlayerDevilData.CONTRACT_SLOTS; i++) {
                ItemStack stack = data.slots().getStackInSlot(i);
                if (!stack.isEmpty()) {
                    data.slots().setStackInSlot(i, ItemStack.EMPTY);
                    player.getInventory().placeItemBackInInventory(stack);
                    denyHybrid(player);
                }
            }
            changed = !data.paid().isEmpty() || !data.recoil().isEmpty();
            data.paid().clear();
            data.recoil().clear();
        }

        for (DevilContract contract : DevilContract.values()) {
            boolean equipped = data.hasContract(contract);
            if (equipped && data.paid().add(contract)) {
                data.recoil().remove(contract);
                ModAdvancements.award(player, ModAdvancements.PRICE_OF_POWER);
                changed = true;
            } else if (!equipped && data.paid().remove(contract)) {
                data.recoil().put(contract, PlayerDevilData.RECOIL_TICKS);
                changed = true;
            }

            MobEffect effect = ModEffects.CONTRACTS.get(contract).get();
            if (equipped && !player.hasEffect(effect)) {
                player.addEffect(permanent(effect, MobEffectInstance.INFINITE_DURATION, 0));
            } else if (!equipped && player.hasEffect(effect)) {
                player.removeEffect(effect);
            }
        }

        updateAngelWeakness(player, data.hasContract(DevilContract.ANGEL));
        updateRecoil(player, data);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
        if (changed) {
            ModNetwork.sync(player);
        }
    }

    /** Плата Ангелу: Слабость I, пока контракт в слоте. */
    private static void updateAngelWeakness(ServerPlayer player, boolean equipped) {
        String tag = ChainsawManMod.MOD_ID + "_angel_weakness";
        MobEffectInstance current = player.getEffect(MobEffects.WEAKNESS);
        if (equipped) {
            if (current == null || !current.isInfiniteDuration()) {
                player.addEffect(permanent(MobEffects.WEAKNESS, MobEffectInstance.INFINITE_DURATION, 0));
            }
            player.getPersistentData().putBoolean(tag, true);
        } else if (player.getPersistentData().getBoolean(tag)) {
            player.getPersistentData().remove(tag);
            if (current != null && current.isInfiniteDuration()) {
                player.removeEffect(MobEffects.WEAKNESS);
            }
        }
    }

    private static void updateRecoil(ServerPlayer player, PlayerDevilData data) {
        MobEffect effect = ModEffects.CONTRACT_RECOIL.get();
        MobEffectInstance current = player.getEffect(effect);
        int hp = Math.min(MAX_RECOIL_HP,
                data.recoil().keySet().stream().mapToInt(DevilContract::price).sum());
        int ticks = data.recoil().values().stream().mapToInt(Integer::intValue).max().orElse(0);
        if (hp == 0) {
            if (current != null) {
                player.removeEffect(effect);
            }
        } else if (current == null || current.getAmplifier() != hp - 1
                || Math.abs(current.getDuration() - ticks) > 20) {
            player.removeEffect(effect);
            player.addEffect(permanent(effect, ticks, hp - 1));
        }
    }

    private static MobEffectInstance permanent(MobEffect effect, int duration, int amplifier) {
        return new MobEffectInstance(effect, duration, amplifier, false, false, true);
    }
}
