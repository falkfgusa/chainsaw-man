package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.capability.HybridType;
import net.minecraft.world.InteractionHand;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.DevilAction;
import com.example.chainsawmanmod.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import com.example.chainsawmanmod.client.anim.DevilAnimation;
import com.example.chainsawmanmod.client.anim.DevilAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientInputEvents {
    private static boolean dashHeld;

    private ClientInputEvents() {
    }

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (Minecraft.getInstance().player == null) {
            dashHeld = false;
            return;
        }
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        send(ModKeyMappings.TRANSFORM, DevilAction.TRANSFORM);
        holdDash();
        send(ModKeyMappings.GRAPPLE, DevilAction.GRAPPLE);
        send(ModKeyMappings.SLOT_1, DevilAction.CONTRACT_SLOT_1);
        send(ModKeyMappings.SLOT_2, DevilAction.CONTRACT_SLOT_2);
        send(ModKeyMappings.SLOTS, DevilAction.OPEN_CONTRACTS);
    }

    /** Взмах клинком. ЛКМ не по существу: удар веером. Попадания по существам сервер видит сам. */
    @SubscribeEvent
    public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.hitResult != null && shootBolt(event, mc)) {
            return;
        }
        if (!event.isAttack() || mc.player == null || mc.hitResult == null
                || !mc.player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::isTransformed).orElse(false)) {
            return;
        }
        DevilAnimation animation = DevilAnimations.get(mc.player);
        if (animation != null) {
            animation.slash();
        }
        if (mc.hitResult.getType() != HitResult.Type.ENTITY) {
            ModNetwork.sendAction(DevilAction.SLASH);
        }
    }

    /** Арбалет с пустой рукой: ЛКМ/ПКМ стреляют. Блоки по-прежнему ломаются и открываются. */
    private static boolean shootBolt(InputEvent.InteractionKeyMappingTriggered event, Minecraft mc) {
        if ((!event.isAttack() && !event.isUseItem()) || event.getHand() != InteractionHand.MAIN_HAND
                || mc.hitResult.getType() == HitResult.Type.BLOCK || !mc.player.getMainHandItem().isEmpty()
                || (event.isUseItem() && !mc.player.getOffhandItem().isEmpty())
                || !mc.player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.isTransformedAs(HybridType.CROSSBOW)).orElse(false)) {
            return false;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        ModNetwork.sendAction(DevilAction.SHOOT);
        return true;
    }

    /** V работает на удержание: сообщаем серверу о нажатии и отпускании. */
    private static void holdDash() {
        boolean down = ModKeyMappings.DASH.isDown();
        if (down != dashHeld) {
            dashHeld = down;
            ModNetwork.sendAction(down ? DevilAction.DASH : DevilAction.DASH_STOP);
        }
        while (ModKeyMappings.DASH.consumeClick()) {
            // накопленные нажатия не нужны
        }
    }

    private static void send(KeyMapping key, DevilAction action) {
        while (key.consumeClick()) {
            ModNetwork.sendAction(action);
        }
    }
}
