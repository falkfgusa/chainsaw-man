package com.example.chainsawmanmod.item;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.server.HybridHandler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Чека гранаты и древний болт: превращают человека в гибрида. */
public class HybridTriggerItem extends Item {
    private final HybridType type;
    /** Чека срабатывает только с Shift или при ХП не выше 6. */
    private final boolean needsTrigger;

    public HybridTriggerItem(HybridType type, boolean needsTrigger, Properties properties) {
        super(properties);
        this.type = type;
        this.needsTrigger = needsTrigger;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null) {
            return InteractionResultHolder.fail(stack);
        }
        String problem = data.isHybrid() ? "already_hybrid"
                : needsTrigger && !player.isShiftKeyDown() && player.getHealth() > 6.0F ? "pin_condition" : null;
        if (problem != null) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message." + ChainsawManMod.MOD_ID + "." + problem), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            HybridHandler.change(serverPlayer, data, type);
            serverPlayer.serverLevel().sendParticles(ParticleTypes.SMOKE,
                    player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.4, 0.6, 0.4, 0.05);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.PLAYERS, 1.5F, 0.6F);
            player.displayClientMessage(
                    Component.translatable("message." + ChainsawManMod.MOD_ID + ".became_" + type.id()), false);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
