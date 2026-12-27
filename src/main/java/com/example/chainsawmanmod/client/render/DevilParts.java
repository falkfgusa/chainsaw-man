package com.example.chainsawmanmod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

public final class DevilParts {
    private static final DevilPart HEAD = new DevilPart("disc_head");
    private static final DevilPart ARM = new DevilPart("disc_arm");
    private static final GeoObjectRenderer<DevilPart> RENDERER = new GeoObjectRenderer<>(new DevilPartModel());

    private DevilParts() {
    }

    /** Ожидает систему координат с осью Y вверх. */
    public static void head(PoseStack pose, MultiBufferSource buffers, int light) {
        render(HEAD, pose, buffers, light);
    }

    public static void arm(PoseStack pose, MultiBufferSource buffers, int light) {
        render(ARM, pose, buffers, light);
    }

    private static void render(DevilPart part, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        // Отменяет внутренний сдвиг GeoObjectRenderer
        pose.translate(-0.5F, -0.51F, -0.5F);
        RENDERER.render(pose, part, buffers, RenderType.entityCutoutNoCull(DevilPartModel.TEXTURE), null, light);
        pose.popPose();
    }
}
