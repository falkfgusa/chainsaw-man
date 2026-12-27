package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.BloodOrbEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Светящийся квадрат, всегда повёрнутый к камере. */
public class BloodOrbRenderer extends EntityRenderer<BloodOrbEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/blood_orb.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    public BloodOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(BloodOrbEntity orb, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0F, 0.15F, 0F);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.YP.rotationDegrees(180F));
        float size = 0.4F + 0.05F * (float) Math.sin((orb.tickCount + partialTick) * 0.4F);
        pose.scale(size, size, size);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        vertex(vc, m, n, -0.5F, -0.5F, 0F, 1F);
        vertex(vc, m, n, 0.5F, -0.5F, 1F, 1F);
        vertex(vc, m, n, 0.5F, 0.5F, 1F, 0F);
        vertex(vc, m, n, -0.5F, 0.5F, 0F, 0F);
        pose.popPose();
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float u, float v) {
        vc.vertex(m, x, y, 0F).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(FULL_BRIGHT).normal(n, 0F, 1F, 0F).endVertex();
    }

    @Override
    protected int getBlockLightLevel(BloodOrbEntity orb, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(BloodOrbEntity orb) {
        return TEXTURE;
    }
}
