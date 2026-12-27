package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

public class ChainsawLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public ChainsawLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        boolean active = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::isTransformed).orElse(false);
        if (!active || player.isInvisible()) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        boolean slim = "slim".equals(player.getModelName());

        pose.pushPose();
        model.head.translateAndRotate(pose);
        SawModels.renderHeadCrest(pose, buffers, light, ageInTicks);
        pose.popPose();

        pose.pushPose();
        model.rightArm.translateAndRotate(pose);
        SawModels.renderArmSaw(pose, buffers, light, ageInTicks, -1, slim);
        pose.popPose();

        pose.pushPose();
        model.leftArm.translateAndRotate(pose);
        SawModels.renderArmSaw(pose, buffers, light, ageInTicks, 1, slim);
        pose.popPose();
    }
}
