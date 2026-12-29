package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class DevilParts {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/devil_form.png");
    private static final ModelPart HEAD = createHead();
    private static final ModelPart ARM = createArm();

    private DevilParts() {
    }

    /** Ожидает систему координат с осью Y вверх. */
    public static void head(PoseStack pose, MultiBufferSource buffers, int light) {
        // Зубцы бегут вдоль клинка: назад по +Z
        HEAD.getChild("teeth").z = chainShift();
        render(HEAD, pose, buffers, light, 0F);
    }

    /** outerX: смещение клинка от центра руки наружу, в пикселях модели. */
    public static void arm(PoseStack pose, MultiBufferSource buffers, int light, float outerX) {
        // Зубцы бегут вдоль клинка: к кулаку по +Y
        ARM.getChild("teeth").y = chainShift();
        render(ARM, pose, buffers, light, outerX);
    }

    /** Сдвиг цепи 0..2 px (шаг зубцов), цикл 100 мс. */
    private static float chainShift() {
        return (Util.getMillis() % 100L) / 50F;
    }

    private static void render(ModelPart part, PoseStack pose, MultiBufferSource buffers, int light, float x) {
        pose.pushPose();
        // Возврат в координаты ванильной модели (Y вниз, -Z вперёд)
        pose.mulPose(Axis.ZP.rotationDegrees(180F));
        pose.translate(x / 16F, 0F, 0F);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        part.render(pose, consumer, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** Горизонтальный клинок из лба: от z=-4 вперёд на 14 px. */
    private static ModelPart createHead() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -5.5F, -18F, 3F, 1F, 14F)
                .texOffs(0, 32).addBox(-0.5F, -5.5F, -19F, 1F, 1F, 1F), PartPose.ZERO);

        CubeListBuilder teeth = CubeListBuilder.create().texOffs(0, 32);
        for (int i = 0; i < 6; i++) {
            float z = -17F + i * 2F;
            teeth.addBox(-2.5F, -5.5F, z, 1F, 1F, 1F);
            teeth.addBox(1.5F, -5.5F, z, 1F, 1F, 1F);
        }
        root.addOrReplaceChild("teeth", teeth, PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    /** Клинок вдоль руки: от предплечья (y=3) до y=19, кулак кончается на y=10. */
    private static ModelPart createArm() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-0.5F, 5F, -1.5F, 1F, 16F, 3F)
                .texOffs(0, 32).addBox(-0.5F, 21F, -0.5F, 1F, 1F, 1F), PartPose.ZERO);

        CubeListBuilder teeth = CubeListBuilder.create().texOffs(0, 32);
        for (int i = 0; i < 5; i++) {
            float y = 10F + i * 2F; // зубцы только за кулаком
            teeth.addBox(-0.5F, y, -2.5F, 1F, 1F, 1F);
            teeth.addBox(-0.5F, y, 1.5F, 1F, 1F, 1F);
        }
        root.addOrReplaceChild("teeth", teeth, PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }
}
