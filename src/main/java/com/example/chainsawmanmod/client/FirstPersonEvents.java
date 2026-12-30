package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.item.WarWeaponItem;

import com.example.chainsawmanmod.client.render.HybridLayer;

import com.example.chainsawmanmod.capability.HybridType;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.client.render.DevilParts;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.example.chainsawmanmod.client.anim.DevilAnimation;
import com.example.chainsawmanmod.client.anim.DevilAnimations;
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
        if (player == null) {
            return;
        }
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null || !data.isTransformed()) {
            return;
        }
        // Оружие Войны в правой руке и есть оружие формы: его рисует ваниль
        if (data.getHybridType() == HybridType.WAR && event.getHand() == InteractionHand.MAIN_HAND
                && event.getItemStack().getItem() instanceof WarWeaponItem) {
            return;
        }
        // У Крови нет ручного оружия: пустая рука остаётся ванильной, предметы скрыты
        if (data.getHybridType() == HybridType.BLOOD && event.getHand() == InteractionHand.MAIN_HAND
                && event.getItemStack().isEmpty()) {
            return;
        }
        // В форме не видно ни предметов, ни ванильных рук в обеих руках: только оружие формы
        event.setCanceled(true);
        if (event.getHand() != InteractionHand.MAIN_HAND || player.isInvisible()) {
            return;
        }
        if (data.getHybridType() != HybridType.CHAINSAW) {
            float swing = (float) Math.sin(Math.sqrt(event.getSwingProgress()) * Math.PI);
            boolean mainRight = player.getMainArm() == HumanoidArm.RIGHT;
            for (boolean right : new boolean[]{true, false}) {
                float lunge = right == mainRight ? swing : 0F;
                PoseStack stack = event.getPoseStack();
                stack.pushPose();
                stack.translate((right ? 0.55F : -0.55F) * (1F - lunge * 0.6F), -0.45F, -0.2F - lunge * 0.3F);
                stack.mulPose(Axis.XP.rotationDegrees(90F - lunge * 15F));
                stack.scale(0.8F, 0.8F, 0.8F);
                HybridLayer.firstPerson(stack, event.getMultiBufferSource(), event.getPackedLight(), player, right);
                stack.popPose();
            }
            return;
        }
        float side = player.getMainArm() == HumanoidArm.RIGHT ? 1F : -1F;
        PoseStack pose = event.getPoseStack();

        DevilAnimation animation = DevilAnimations.get(player);
        float progress = animation == null ? -1F : animation.slashProgress(event.getPartialTick());
        if (animation != null && animation.isVortex()) {
            // Оба клинка кружат вокруг камеры
            pose.pushPose();
            pose.mulPose(Axis.YP.rotation(animation.spinAngle(event.getPartialTick())));
            blade(event, 1F, 0F);
            blade(event, -1F, 0F);
            pose.popPose();
        } else if (progress < 0F) {
            float swing = (float) Math.sin(Math.sqrt(event.getSwingProgress()) * Math.PI);
            pose.pushPose();
            pose.translate(side * 0.55F, -0.45F - swing * 0.1F, -0.2F - swing * 0.25F);
            pose.mulPose(Axis.XP.rotationDegrees(90F - swing * 20F));
            pose.scale(0.8F, 0.8F, 0.8F);
            DevilParts.arm(pose, event.getMultiBufferSource(), event.getPackedLight(), 0F);
            pose.popPose();
        } else {
            float slashSide = animation.slashRight() ? 1F : -1F;
            if (slashSide != side) {
                blade(event, side, 0F); // ведущая рука остаётся на месте
            }
            blade(event, slashSide, progress);
        }
    }

    /** progress 0..1: клинок со стороны side проносится наискось через экран. */
    private static void blade(RenderHandEvent event, float side, float progress) {
        float weight = Math.min(1F, (float) Math.sin(progress * Math.PI) * 1.6F);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(side * (0.55F - weight * progress * 0.8F), -0.45F + weight * 0.1F,
                -0.2F - weight * 0.3F);
        pose.mulPose(Axis.YP.rotationDegrees(side * weight * (-40F + 100F * progress)));
        pose.mulPose(Axis.XP.rotationDegrees(90F - weight * 10F));
        pose.scale(0.8F, 0.8F, 0.8F);
        DevilParts.arm(pose, event.getMultiBufferSource(), event.getPackedLight(), 0F);
        pose.popPose();
    }
}
