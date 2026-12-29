package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.client.anim.DevilAnimation;
import com.example.chainsawmanmod.client.anim.DevilAnimations;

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

    // Форма арбалета: направляющие и болты на голове
    private static final ModelPart HEAD_RAILS = bake(new float[][]{
            {-5.2F, -7F, -8F, 1.2F, 1.6F, 12F}, {4F, -7F, -8F, 1.2F, 1.6F, 12F},
            {-7F, -9F, -5F, 14F, 1.2F, 1.2F}, {-8F, -9F, -4F, 1.2F, 1.2F, 2F},
            {6.8F, -9F, -4F, 1.2F, 1.2F, 2F}, {-1F, -9.4F, -5F, 2F, 1.2F, 6F}});
    private static final ModelPart HEAD_BOLTS = bake(new float[][]{
            {-4.9F, -6.5F, -11F, 0.6F, 0.6F, 3F}, {4.3F, -6.5F, -11F, 0.6F, 0.6F, 3F},
            {-0.3F, -9.2F, -8F, 0.6F, 0.6F, 3F}});
    private static final ModelPart[] CB_RIGHT_WIDE = createCrossbow(-3F, true);
    private static final ModelPart[] CB_RIGHT_SLIM = createCrossbow(-2F, true);
    private static final ModelPart[] CB_LEFT_WIDE = createCrossbow(3F, false);
    private static final ModelPart[] CB_LEFT_SLIM = createCrossbow(2F, false);

    // Катана: накладка до формы, клинок из лба, фуражка, изогнутые клинки
    private static final ModelPart BRACER = bake(new float[][]{{-1.4F, 4F, -2.5F, 4.8F, 5F, 5F}});
    private static final ModelPart BRACER_SLIM = bake(new float[][]{{-1.4F, 4F, -2.5F, 3.8F, 5F, 5F}});
    private static final ModelPart CAP = bake(new float[][]{
            {-4.7F, -9.6F, -4.7F, 9.4F, 2.2F, 9.4F}, {-4.2F, -7.6F, -7.2F, 8.4F, 0.6F, 2.6F}});
    private static final ModelPart CAP_BADGE = bake(new float[][]{{-1F, -9.2F, -4.9F, 2F, 1.4F, 0.3F}});
    private static final ModelPart HEAD_BLADE = bake(new float[][]{
            {-0.3F, -6.2F, -17F, 0.6F, 1.6F, 13F}, {-0.3F, -6.2F, -18.5F, 0.6F, 0.9F, 1.5F}});
    private static final ModelPart KATANA_RIGHT_WIDE = curved(-3.9F);
    private static final ModelPart KATANA_RIGHT_SLIM = curved(-2.9F);
    private static final ModelPart KATANA_LEFT_WIDE = curved(3.3F);
    private static final ModelPart KATANA_LEFT_SLIM = curved(2.3F);

    /** Изогнутый клинок из ступенчатых сегментов вдоль внешней стороны предплечья. */
    private static ModelPart curved(float x) {
        return bake(new float[][]{
                {x, 3F, -0.8F, 0.6F, 5F, 1.8F}, {x, 8F, -1.3F, 0.6F, 4F, 1.8F},
                {x, 12F, -2.1F, 0.6F, 4F, 1.7F}, {x, 16F, -3.1F, 0.6F, 3F, 1.6F},
                {x, 19F, -3.8F, 0.6F, 2F, 1F}});
    }

    /** Оружие формы от первого лица в координатах руки (кроме пилы). */
    public static void firstPerson(PoseStack pose, MultiBufferSource buffers, int light,
                                   AbstractClientPlayer player, boolean right) {
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null) {
            return;
        }
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        boolean slim = "slim".equals(player.getModelName());
        ModelPart arm = new ModelPart(java.util.List.of(), java.util.Map.of());
        pose.pushPose();
        pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180F));
        pose.translate((right ? 1F : -1F) / 16F, 0F, 0F);
        switch (data.getHybridType()) {
            case BOMB -> gauntlet(pose, out, light, arm,
                    right ? (slim ? RIGHT_SLIM : RIGHT_WIDE) : (slim ? LEFT_SLIM : LEFT_WIDE),
                    0x2B2E34, 0x6D737C, 0xA8321E);
            case CROSSBOW -> gauntlet(pose, out, light, arm,
                    right ? (slim ? CB_RIGHT_SLIM : CB_RIGHT_WIDE) : (slim ? CB_LEFT_SLIM : CB_LEFT_WIDE),
                    0x25242B, 0x4A4552, 0xC4C9D0);
            case WAR -> war(pose, out, light, arm,
                    right ? (slim ? WAR_RIGHT_SLIM : WAR_RIGHT_WIDE) : (slim ? WAR_LEFT_SLIM : WAR_LEFT_WIDE));
            case KATANA -> draw(pose, out, light, arm,
                    right ? (slim ? KATANA_RIGHT_SLIM : KATANA_RIGHT_WIDE)
                            : (slim ? KATANA_LEFT_SLIM : KATANA_LEFT_WIDE), 0xD8DEE6);
            default -> {
            }
        }
        pose.popPose();
    }

    // Война: шрамы, ленты, наплечники и призрачные клинки залпа
    private static final ModelPart SCARS = bake(new float[][]{
            {-3.6F, -3F, -4.55F, 2F, 0.4F, 0.3F}, {-3.6F, -3F, -4.55F, 0.4F, 1.6F, 0.3F},
            {-3.2F, -1.8F, -4.55F, 1.2F, 0.4F, 0.3F}, {1.6F, -3F, -4.55F, 2F, 0.4F, 0.3F},
            {3.2F, -3F, -4.55F, 0.4F, 1.6F, 0.3F}, {2F, -1.8F, -4.55F, 1.2F, 0.4F, 0.3F},
            {-1.6F, -7.4F, -4.55F, 3.2F, 0.4F, 0.3F}, {1.2F, -7.4F, -4.55F, 0.4F, 1.4F, 0.3F},
            {-0.4F, -6.4F, -4.55F, 1.8F, 0.4F, 0.3F}});
    private static final ModelPart[] WAR_RIGHT_WIDE = createWarArm(-3F, 4F, true);
    private static final ModelPart[] WAR_RIGHT_SLIM = createWarArm(-2F, 3F, true);
    private static final ModelPart[] WAR_LEFT_WIDE = createWarArm(-1F, 4F, false);
    private static final ModelPart[] WAR_LEFT_SLIM = createWarArm(-1F, 3F, false);
    private static final ModelPart GHOST_BLADE = bake(new float[][]{
            {-0.6F, -5F, -0.3F, 1.2F, 9F, 0.6F}, {-0.3F, 4F, -0.3F, 0.6F, 2F, 0.6F},
            {-1.8F, -5.8F, -0.4F, 3.6F, 0.8F, 0.8F}, {-0.4F, -8.4F, -0.4F, 0.8F, 2.6F, 0.8F}});

    /** Ленты по спирали вокруг руки и наплечник сверху. */
    private static ModelPart[] createWarArm(float x, float width, boolean right) {
        float out = right ? x - 1.2F : x + width - 1.8F;
        return new ModelPart[]{
                bake(new float[][]{
                        {x - 0.45F, 2.5F, -2.45F, width + 0.9F, 0.9F, 4.9F},
                        {x - 0.45F, 5F, -2.45F, width + 0.9F, 0.9F, 4.9F},
                        {x - 0.45F, 7.5F, -2.45F, width + 0.9F, 0.9F, 4.9F},
                        {right ? x - 0.8F : x + width + 0.3F, 8F, 1F, 0.5F, 6F, 1.2F}}),
                bake(new float[][]{{out, -3F, -3F, 3F, 2.6F, 6F}, {out + 0.5F, -3.8F, -2F, 2F, 0.8F, 4F}})};
    }

    private static void war(PoseStack pose, VertexConsumer out, int light, ModelPart arm, ModelPart[] parts) {
        draw(pose, out, light, arm, parts[0], 0x6E0F18);
        draw(pose, out, light, arm, parts[1], 0x3D0A12);
    }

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
                case KATANA -> draw(pose, out, light, model.leftArm,
                        "slim".equals(player.getModelName()) ? BRACER_SLIM : BRACER, 0x1C1A20);
                case WAR -> draw(pose, out, light, model.head, SCARS, 0x4A2C2C);
                default -> {
                }
            }
        } else if (data.getHybridType() == HybridType.WAR) {
            boolean slim = "slim".equals(player.getModelName());
            draw(pose, out, FULL_BRIGHT, model.head, SCARS, 0xFF2030);
            war(pose, out, light, model.rightArm, slim ? WAR_RIGHT_SLIM : WAR_RIGHT_WIDE);
            war(pose, out, light, model.leftArm, slim ? WAR_LEFT_SLIM : WAR_LEFT_WIDE);
            DevilAnimation animation = DevilAnimations.get(player);
            int blades = animation == null ? 0 : animation.blades();
            // Дуга из клинков за спиной (+Z), слегка покачивается
            for (int i = 0; i < blades; i++) {
                double angle = Math.PI * (0.15 + 0.14 * i);
                pose.pushPose();
                pose.translate(Math.cos(angle) * 1.1, -Math.sin(angle) * 0.8
                        + Math.sin((ageInTicks + i * 7) * 0.12) * 0.05, 0.55);
                pose.scale(1.4F, 1.4F, 1.4F);
                GHOST_BLADE.render(pose, out, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.95F, 0.25F, 0.3F, 1F);
                pose.popPose();
            }
        } else if (data.getHybridType() == HybridType.KATANA) {
            boolean slim = "slim".equals(player.getModelName());
            draw(pose, out, light, model.head, CAP, 0x17161B);
            draw(pose, out, light, model.head, CAP_BADGE, 0xC9B458);
            draw(pose, out, light, model.head, HEAD_BLADE, 0xD8DEE6);
            draw(pose, out, light, model.rightArm, slim ? KATANA_RIGHT_SLIM : KATANA_RIGHT_WIDE, 0xD8DEE6);
            draw(pose, out, light, model.leftArm, slim ? KATANA_LEFT_SLIM : KATANA_LEFT_WIDE, 0xD8DEE6);
        } else if (data.getHybridType() == HybridType.CROSSBOW) {
            draw(pose, out, light, model.head, HEAD_RAILS, 0x25242B);
            draw(pose, out, light, model.head, HEAD_BOLTS, 0xC4C9D0);
            boolean slim = "slim".equals(player.getModelName());
            gauntlet(pose, out, light, model.rightArm, slim ? CB_RIGHT_SLIM : CB_RIGHT_WIDE, 0x25242B, 0x4A4552, 0xC4C9D0);
            gauntlet(pose, out, light, model.leftArm, slim ? CB_LEFT_SLIM : CB_LEFT_WIDE, 0x25242B, 0x4A4552, 0xC4C9D0);
        } else if (data.getHybridType() == HybridType.BOMB) {
            draw(pose, out, light, model.head, HELMET, 0x2B2E34);
            draw(pose, out, light, model.head, BANDS, 0x6D737C);
            draw(pose, out, light, model.head, FUSE, 0x8A7048);
            boolean flicker = (player.tickCount / 3) % 2 == 0;
            draw(pose, out, FULL_BRIGHT, model.head, SPARK, flicker ? 0xFFB020 : 0xFF5A10);
            boolean slim = "slim".equals(player.getModelName());
            gauntlet(pose, out, light, model.rightArm, slim ? RIGHT_SLIM : RIGHT_WIDE, 0x2B2E34, 0x6D737C, 0xA8321E);
            gauntlet(pose, out, light, model.leftArm, slim ? LEFT_SLIM : LEFT_WIDE, 0x2B2E34, 0x6D737C, 0xA8321E);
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

    private static void gauntlet(PoseStack pose, VertexConsumer out, int light, ModelPart arm, ModelPart[] parts,
                                 int base, int trim, int accent) {
        draw(pose, out, light, arm, parts[0], base);
        draw(pose, out, light, arm, parts[1], trim);
        draw(pose, out, light, arm, parts[2], accent);
    }

    /** edge: наружная грань руки. Направляющая, плечи арбалета и болты вдоль предплечья. */
    private static ModelPart[] createCrossbow(float edge, boolean right) {
        float out = right ? -1F : 1F;
        float rail = right ? edge - 1.4F : edge;
        return new ModelPart[]{
                bake(new float[][]{{rail, 1F, -1F, 1.4F, 12F, 2F}}),
                bake(new float[][]{
                        {rail + out * 0.3F, 9F, -5F, 0.8F, 1.2F, 10F},
                        {rail + out * 0.3F, 7.5F, -6F, 0.8F, 1.5F, 1.2F},
                        {rail + out * 0.3F, 7.5F, 4.8F, 0.8F, 1.5F, 1.2F}}),
                bake(new float[][]{
                        {rail + out * 1F, 4F, -0.3F, 0.6F, 11F, 0.6F},
                        {rail + out * 1F, 13F, -0.8F, 0.6F, 1F, 1.6F}})};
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
