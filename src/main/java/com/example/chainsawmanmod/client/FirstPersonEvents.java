package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.client.render.DevilParts;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Наруч с диском от первого лица: виден и с предметом, и с пустой рукой. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class FirstPersonEvents {
    private FirstPersonEvents() {
    }

    @SubscribeEvent
    public static void renderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || event.getHand() != InteractionHand.MAIN_HAND || player.isInvisible()) {
            return;
        }
        boolean active = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::isTransformed).orElse(false);
        if (!active) {
            return;
        }
        float side = player.getMainArm() == HumanoidArm.RIGHT ? 1F : -1F;
        float swing = (float) Math.sin(Math.sqrt(event.getSwingProgress()) * Math.PI);

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(side * 0.55F, -0.45F - swing * 0.1F, -0.2F - swing * 0.25F);
        pose.mulPose(Axis.XP.rotationDegrees(90F - swing * 20F));
        pose.scale(0.8F, 0.8F, 0.8F);
        DevilParts.arm(pose, event.getMultiBufferSource(), event.getPackedLight(), -2.75F);
        pose.popPose();

        if (event.getItemStack().isEmpty()) {
            event.setCanceled(true); // не рисовать вторую, ванильную руку
        }
    }
}
