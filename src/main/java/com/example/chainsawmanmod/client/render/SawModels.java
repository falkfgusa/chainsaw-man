package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Пилы из цветных параллелепипедов. Все размеры в пикселях модели (1/16 блока),
 * ось Y направлена вниз, -Z вперёд.
 */
public final class SawModels {
    private static final ResourceLocation WHITE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/white.png");

    private static final int STEEL = 0x9AA3AD;
    private static final int DARK = 0x262A30;
    private static final int BRASS = 0xB08D45;
    private static final int TEETH = 0xE6E9EC;
    private static final int BLOOD = 0x7A0610;

    private SawModels() {
    }

    /** Гребень-клинок поверх головы. Вызывать после head.translateAndRotate. */
    public static void renderHeadCrest(PoseStack pose, MultiBufferSource buffers, int light, float time) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        // Корпус мотора на затылке
        box(pose, vc, light, DARK, -2F, -11F, 3F, 2F, -8F, 7F);
        box(pose, vc, light, BRASS, -2.3F, -10F, 4F, 2.3F, -9F, 6F);
        // Шина идёт спереди назад
        box(pose, vc, light, STEEL, -0.5F, -12F, -5F, 0.5F, -8.5F, 3F);
        box(pose, vc, light, BLOOD, -0.6F, -10.5F, -4F, 0.6F, -10F, 0F);
        // Зубья бегут по контуру в плоскости YZ
        chain(pose, vc, light, time, -5F, 3F, -12F, -8.5F);
    }

    /** Наруч-пила. side: -1 для правой руки, +1 для левой. */
    public static void renderArmSaw(PoseStack pose, MultiBufferSource buffers, int light, float time,
                                    int side, boolean slim) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        float outer = slim ? 2F : 3F; // наружная грань руки
        pose.pushPose();
        pose.translate(side * (outer + 1F) / 16F, 0F, 0F);
        box(pose, vc, light, DARK, -1.2F, 3F, -2.5F, 1.2F, 9F, 2.5F);
        box(pose, vc, light, BRASS, -1.4F, 4F, -1.5F, 1.4F, 5F, 1.5F);
        box(pose, vc, light, BRASS, -1.4F, 7F, -1.5F, 1.4F, 8F, 1.5F);
        box(pose, vc, light, STEEL, -0.5F, 9F, -1.5F, 0.5F, 18F, 1.5F);
        box(pose, vc, light, BLOOD, -0.6F, 13F, -0.5F, 0.6F, 17F, 0.5F);
        chain(pose, vc, light, time, -1.5F, 1.5F, 9F, 18F);
        pose.popPose();
    }

    /** Зубья по периметру прямоугольника: a вдоль оси Z, b вдоль оси Y. */
    private static void chain(PoseStack pose, VertexConsumer vc, int light, float time,
                              float aMin, float aMax, float bMin, float bMax) {
        float length = aMax - aMin;
        float height = bMax - bMin;
        float perimeter = 2F * (length + height);
        int count = (int) (perimeter / 1.6F);
        for (int i = 0; i < count; i++) {
            float d = (i * perimeter / count + time * 0.9F) % perimeter;
            float a;
            float b;
            if (d < length) {
                a = aMin + d;
                b = bMin;
            } else if (d < length + height) {
                a = aMax;
                b = bMin + (d - length);
            } else if (d < 2F * length + height) {
                a = aMax - (d - length - height);
                b = bMax;
            } else {
                a = aMin;
                b = bMax - (d - 2F * length - height);
            }
            box(pose, vc, light, TEETH, -0.35F, b - 0.45F, a - 0.45F, 0.35F, b + 0.45F, a + 0.45F);
        }
    }

    private static void box(PoseStack pose, VertexConsumer vc, int light, int color,
                            float x1, float y1, float z1, float x2, float y2, float z2) {
        x1 /= 16F;
        y1 /= 16F;
        z1 /= 16F;
        x2 /= 16F;
        y2 /= 16F;
        z2 /= 16F;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        quad(vc, m, n, light, color, 0, -1, 0, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        quad(vc, m, n, light, color, 0, 1, 0, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1);
        quad(vc, m, n, light, color, 0, 0, -1, x1, y2, z1, x2, y2, z1, x2, y1, z1, x1, y1, z1);
        quad(vc, m, n, light, color, 0, 0, 1, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        quad(vc, m, n, light, color, -1, 0, 0, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        quad(vc, m, n, light, color, 1, 0, 0, x2, y2, z1, x2, y2, z2, x2, y1, z2, x2, y1, z1);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n, int light, int color,
                             float nx, float ny, float nz, float... v) {
        int r = (color >> 16) & 255;
        int g = (color >> 8) & 255;
        int b = color & 255;
        for (int i = 0; i < 12; i += 3) {
            vc.vertex(m, v[i], v[i + 1], v[i + 2])
                    .color(r, g, b, 255)
                    .uv(0.5F, 0.5F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light)
                    .normal(n, nx, ny, nz)
                    .endVertex();
        }
    }
}
