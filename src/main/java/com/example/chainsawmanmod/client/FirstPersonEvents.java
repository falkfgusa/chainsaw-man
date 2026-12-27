package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.client.render.SawModels;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Пила на руке от первого лица (видна, когда рука пустая). */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class FirstPersonEvents {
    private FirstPersonEvents() {
    }

    @SubscribeEvent
    public static void renderArm(RenderArmEvent event) {
        AbstractClientPlayer player = event.getPlayer();
        boolean active = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::isTransformed).orElse(false);
        if (!active) {
            return;
        }
        boolean slim = "slim".equals(player.getModelName());
        int side = event.getArm() == HumanoidArm.RIGHT ? -1 : 1;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        // Точка вращения руки в модели игрока
        pose.translate(side * 5F / 16F, (slim ? 2.5F : 2F) / 16F, 0F);
        SawModels.renderArmSaw(pose, event.getMultiBufferSource(), event.getPackedLight(),
                player.tickCount, side, slim);
        pose.popPose();
    }
}
