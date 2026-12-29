package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Детали гибридов из простых кубов: приметы до превращения и облик Бомбы. */
public class HybridLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WHITE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/white.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    // Шнур стартера с кольцом (координаты туловища)
    private static final ModelPart CORD = bake(new float[][]{
            {-0.3F, 0.5F, -2.7F, 0.6F, 4.5F, 0.4F}, {-1F, 0F, -2.8F, 2F, 1F, 0.6F}});
    private static final ModelPart RING = bake(new float[][]{
            {-1.5F, 5F, -2.9F, 3F, 0.6F, 0.6F}, {-1.5F, 7.4F, -2.9F, 3F, 0.6F, 0.6F},
            {-1.5F, 5.6F, -2.9F, 0.6F, 1.8F, 0.6F}, {0.9F, 5.6F, -2.9F, 0.6F, 1.8F, 0.6F}});
    // Хомут и чека
    private static final ModelPart COLLAR = bake(new float[][]{
            {-4.4F, -0.4F, -2.8F, 8.8F, 1.4F, 0.6F}, {-4.4F, -0.4F, 2.2F, 8.8F, 1.4F, 0.6F},
            {-4.4F, -0.4F, -2.2F, 0.6F, 1.4F, 4.4F}, {3.8F, -0.4F, -2.2F, 0.6F, 1.4F, 4.4F}});
    private static final ModelPart PIN = bake(new float[][]{
            {1.2F, 0F, -4.2F, 0.6F, 0.6F, 1.4F}, {0.4F, 0.4F, -4.6F, 2.2F, 0.5F, 0.5F},
            {0.4F, 2F, -4.6F, 2.2F, 0.5F, 0.5F}, {0.4F, 0.9F, -4.6F, 0.5F, 1.1F, 0.5F},
            {2.1F, 0.9F, -4.6F, 0.5F, 1.1F, 0.5F}});
    // Повязка на правом глазу (x < 0) и болт
    private static final ModelPart PATCH = bake(new float[][]{
            {-3.5F, -5F, -4.7F, 3F, 2.4F, 0.4F}, {-4.6F, -4.9F, -4.6F, 9.2F, 0.6F, 0.3F},
            {-4.6F, -4.9F, 4.3F, 9.2F, 0.6F, 0.3F}, {-4.6F, -4.9F, -4.3F, 0.3F, 0.6F, 8.6F},
            {4.3F, -4.9F, -4.3F, 0.3F, 0.6F, 8.6F}});
    private static final ModelPart BOLT = bake(new float[][]{
            {-2.4F, -4.2F, -7.4F, 0.8F, 0.8F, 2.8F}});
    private static final ModelPart FLETCHING = bake(new float[][]{
            {-3F, -4F, -7.6F, 2F, 0.4F, 1F}, {-2.2F, -4.8F, -7.6F, 0.4F, 2F, 1F}});
    // Шлем-торпеда
    private static final ModelPart HELMET = bake(new float[][]{
            {-4.7F, -8.7F, -4.7F, 9.4F, 9.4F, 9.4F}, {-3.5F, -7.8F, -6.7F, 7F, 7F, 2F},
            {-2.2F, -6.5F, -8.2F, 4.4F, 4.4F, 1.5F}, {-1F, -5.3F, -9.4F, 2F, 2F, 1.2F}});
    private static final ModelPart BANDS = bake(new float[][]{
            {-4.85F, -5F, -4.85F, 9.7F, 0.8F, 9.7F}, {-0.6F, -9F, -4F, 1.2F, 0.3F, 8F}});
    private static final ModelPart FUSE = bake(new float[][]{{-0.4F, -11F, 1F, 0.8F, 2.3F, 0.8F}});
    private static final ModelPart SPARK = bake(new float[][]{{-0.7F, -12F, 0.7F, 1.4F, 1.1F, 1.4F}});

    private static final ModelPart[] RIGHT_WIDE = createGauntlet(-3F, 4F, true);
    private static final ModelPart[] RIGHT_SLIM = createGauntlet(-2F, 3F, true);
    private static final ModelPart[] LEFT_WIDE = createGauntlet(-1F, 4F, false);
    private static final ModelPart[] LEFT_SLIM = createGauntlet(-1F, 3F, false);

    public HybridLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null || !data.isHybrid() || player.isInvisible()) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        if (!data.isTransformed()) {
            switch (data.getHybridType()) {
                case CHAINSAW -> {
                    draw(pose, out, light, model.body, CORD, 0x3A3D42);
                    draw(pose, out, light, model.body, RING, 0xC4C9D0);
                }
                case BOMB -> {
                    draw(pose, out, light, model.body, COLLAR, 0x565B63);
                    draw(pose, out, light, model.body, PIN, 0xC9B458);
                }
                case CROSSBOW -> {
                    draw(pose, out, light, model.head, PATCH, 0x121214);
                    draw(pose, out, light, model.head, BOLT, 0x6B4A2B);
                    draw(pose, out, light, model.head, FLETCHING, 0x8C1C1C);
                }
                default -> {
                }
            }
        } else if (data.getHybridType() == HybridType.BOMB) {
            draw(pose, out, light, model.head, HELMET, 0x2B2E34);
            draw(pose, out, light, model.head, BANDS, 0x6D737C);
            draw(pose, out, light, model.head, FUSE, 0x8A7048);
            boolean flicker = (player.tickCount / 3) % 2 == 0;
            draw(pose, out, FULL_BRIGHT, model.head, SPARK, flicker ? 0xFFB020 : 0xFF5A10);
            boolean slim = "slim".equals(player.getModelName());
            gauntlet(pose, out, light, model.rightArm, slim ? RIGHT_SLIM : RIGHT_WIDE);
            gauntlet(pose, out, light, model.leftArm, slim ? LEFT_SLIM : LEFT_WIDE);
        }
    }

    /** Наруч на предплечье: корпус, ремни и три заряда с наружной стороны. */
    private static ModelPart[] createGauntlet(float x, float width, boolean right) {
        float side = right ? x - 1.5F : x + width + 0.5F;
        return new ModelPart[]{
                bake(new float[][]{{x - 0.6F, 4F, -2.6F, width + 1.2F, 5F, 5.2F}}),
                bake(new float[][]{
                        {x - 0.75F, 4.5F, -2.75F, width + 1.5F, 0.7F, 5.5F},
                        {x - 0.75F, 7.8F, -2.75F, width + 1.5F, 0.7F, 5.5F}}),
                bake(new float[][]{
                        {side, 4.6F, -1.8F, 1F, 3.8F, 1F}, {side, 4.6F, -0.5F, 1F, 3.8F, 1F},
                        {side, 4.6F, 0.8F, 1F, 3.8F, 1F}})};
    }

    private static void gauntlet(PoseStack pose, VertexConsumer out, int light, ModelPart arm, ModelPart[] parts) {
        draw(pose, out, light, arm, parts[0], 0x2B2E34);
        draw(pose, out, light, arm, parts[1], 0x6D737C);
        draw(pose, out, light, arm, parts[2], 0xA8321E);
    }

    private static void draw(PoseStack pose, VertexConsumer out, int light, ModelPart anchor,
                             ModelPart part, int color) {
        pose.pushPose();
        anchor.translateAndRotate(pose);
        part.render(pose, out, light, OverlayTexture.NO_OVERLAY,
                (color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1F);
        pose.popPose();
    }

    /** Каждая строка: x, y, z, ширина, высота, глубина в пикселях модели. */
    private static ModelPart bake(float[][] boxes) {
        CubeListBuilder cubes = CubeListBuilder.create().texOffs(0, 0);
        for (float[] b : boxes) {
            cubes.addBox(b[0], b[1], b[2], b[3], b[4], b[5]);
        }
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("main", cubes, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }
}
