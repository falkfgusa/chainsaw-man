package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.capability.HybridType;

import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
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
                .map(d -> d.isTransformedAs(HybridType.CHAINSAW)).orElse(false);
        if (!active || player.isInvisible()) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        float armCenter = "slim".equals(player.getModelName()) ? 0.5F : 1F;

        pose.pushPose();
        model.head.translateAndRotate(pose);
        pose.mulPose(Axis.ZP.rotationDegrees(180F));
        DevilParts.head(pose, buffers, light);
        pose.popPose();

        arm(pose, buffers, light, model.rightArm, -armCenter);
        arm(pose, buffers, light, model.leftArm, armCenter);
    }

    private static void arm(PoseStack pose, MultiBufferSource buffers, int light, ModelPart part, float offset) {
        pose.pushPose();
        part.translateAndRotate(pose);
        pose.translate(offset / 16F, 0F, 0F);
        pose.mulPose(Axis.ZP.rotationDegrees(180F));
        // Внешняя грань руки: 2 px от центра (1.5 px у slim) + зазор под рукав
        DevilParts.arm(pose, buffers, light, Math.signum(offset) * (Math.abs(offset) + 1.75F));
        pose.popPose();
    }
}
