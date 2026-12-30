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
    // Боеголовка-торпеда: сужается вперёд
    private static final ModelPart HELMET = bake(new float[][]{
            {-4.75F, -8.75F, -4.75F, 9.5F, 9.5F, 9.5F}, {-4F, -8F, -6.75F, 8F, 8F, 2F},
            {-3F, -7F, -8.75F, 6F, 6F, 2F}, {-2F, -6F, -10.5F, 4F, 4F, 1.75F}, {-1F, -5F, -12F, 2F, 2F, 1.5F},
            {-3.5F, -7.5F, 4.75F, 7F, 7F, 1.2F}});
    private static final ModelPart BANDS = bake(bombRivets());
    private static final ModelPart VENTS = bake(new float[][]{
            {-4.95F, -6.5F, -3F, 0.3F, 0.8F, 5F}, {-4.95F, -4.6F, -3F, 0.3F, 0.8F, 5F},
            {-4.95F, -2.7F, -3F, 0.3F, 0.8F, 5F}, {4.65F, -6.5F, -3F, 0.3F, 0.8F, 5F},
            {4.65F, -4.6F, -3F, 0.3F, 0.8F, 5F}, {4.65F, -2.7F, -3F, 0.3F, 0.8F, 5F}});
    private static final ModelPart NECK = bake(new float[][]{
            {-5.3F, -0.2F, -5.3F, 10.6F, 1.6F, 1F}, {-5.3F, -0.2F, 4.3F, 10.6F, 1.6F, 1F},
            {-5.3F, -0.2F, -4.3F, 1F, 1.6F, 8.6F}, {4.3F, -0.2F, -4.3F, 1F, 1.6F, 8.6F}});
    private static final ModelPart FUSE = bake(new float[][]{
            {-0.5F, -10F, 0.5F, 1F, 1.4F, 1F}, {-0.5F, -11F, 1F, 1F, 1.2F, 1F},
            {-0.5F, -11.7F, 1.8F, 1F, 1F, 1F}, {-0.5F, -11.9F, 2.7F, 1F, 0.9F, 1F}});
    private static final ModelPart SPARK = bake(new float[][]{
            {-0.8F, -12.3F, 3.6F, 1.6F, 1.6F, 1.4F}, {-0.3F, -13.2F, 4F, 0.6F, 1F, 0.6F}});

    // Кровь: два рожка до формы, в форме четыре крупных рога и шипы на плечах
    private static final ModelPart SMALL_HORNS = bake(mirrored(new float[][]{
            {-3F, -9.2F, -4.3F, 1.4F, 1.6F, 1.4F}, {-2.8F, -10.2F, -4.5F, 1F, 1F, 1F}}));
    private static final ModelPart BIG_HORNS = bake(mirrored(new float[][]{
            // передняя пара: вверх и вперёд
            {-3.6F, -10F, -4.6F, 2F, 2.4F, 2F}, {-3.9F, -11.8F, -5.2F, 1.7F, 2F, 1.7F},
            {-4F, -13.4F, -6.2F, 1.3F, 1.8F, 1.4F},
            // боковая пара: в стороны и вверх
            {-6F, -7.6F, -1F, 2F, 2.2F, 2.2F}, {-7.4F, -9.2F, -0.8F, 1.8F, 2.2F, 1.8F},
            {-8F, -11.4F, -0.8F, 1.4F, 2.4F, 1.4F}}));
    private static final ModelPart HORN_TIPS = bake(mirrored(new float[][]{
            {-3.9F, -14.4F, -7F, 0.9F, 1.2F, 1F}, {-7.8F, -13F, -0.6F, 0.9F, 1.6F, 0.9F}}));
    private static final ModelPart SPIKES_RIGHT_WIDE = spikes(-3F, 4F, -1F);
    private static final ModelPart SPIKES_RIGHT_SLIM = spikes(-2F, 3F, -1F);
    private static final ModelPart SPIKES_LEFT_WIDE = spikes(-1F, 4F, 1F);
    private static final ModelPart SPIKES_LEFT_SLIM = spikes(-1F, 3F, 1F);

    /** Каждый куб плюс его отражение по оси X. */
    private static float[][] mirrored(float[][] half) {
        float[][] boxes = new float[half.length * 2][];
        for (int i = 0; i < half.length; i++) {
            float[] b = half[i];
            boxes[i * 2] = b;
            boxes[i * 2 + 1] = new float[]{-b[0] - b[3], b[1], b[2], b[3], b[4], b[5]};
        }
        return boxes;
    }

    /** Наплечник с двумя шипами; side: наружная сторона руки. */
    private static ModelPart spikes(float x, float width, float side) {
        float outer = side < 0 ? x - 0.6F : x + width - 1.4F;
        return bake(new float[][]{
                {x - 0.4F, -2.8F, -2.5F, width + 0.8F, 1.6F, 5F},
                {outer, -4.6F, -1.6F, 2F, 1.8F, 1.4F}, {outer + side * 0.7F, -6.4F, -1.3F, 1F, 2F, 0.8F},
                {outer, -4F, 0.6F, 2F, 1.2F, 1.4F}, {outer + side * 0.7F, -5.4F, 0.9F, 1F, 1.6F, 0.8F}});
    }

    /** Заклёпки по стыкам секций боеголовки. */
    private static float[][] bombRivets() {
        float[][] rings = {{4.75F, -4.6F}, {4F, -6.6F}, {3F, -8.6F}}; // полуширина, z
        float[][] boxes = new float[rings.length * 8][];
        int n = 0;
        for (float[] ring : rings) {
            float r = ring[0] + 0.15F;
            float[][] points = {{-r, -r}, {0, -r}, {r, -r}, {-r, 0}, {r, 0}, {-r, r}, {0, r}, {r, r}};
            for (float[] p : points) {
                boxes[n++] = new float[]{p[0] - 0.35F, -4F + p[1] - 0.35F, ring[1] - 0.35F, 0.7F, 0.7F, 0.7F};
            }
        }
        return boxes;
    }

    private static final ModelPart[] RIGHT_WIDE = createGauntlet(-3F, 4F, true);
    private static final ModelPart[] RIGHT_SLIM = createGauntlet(-2F, 3F, true);
    private static final ModelPart[] LEFT_WIDE = createGauntlet(-1F, 4F, false);
    private static final ModelPart[] LEFT_SLIM = createGauntlet(-1F, 3F, false);
    private static final ModelPart[] CB_RIGHT_WIDE = createCrossbow(-3F, true);
    private static final ModelPart[] CB_RIGHT_SLIM = createCrossbow(-2F, true);
    private static final ModelPart[] CB_LEFT_WIDE = createCrossbow(3F, false);
    private static final ModelPart[] CB_LEFT_SLIM = createCrossbow(2F, false);

    private static final ModelPart CB_HELMET = bake(new float[][]{
            {-4.75F, -8.8F, -4.75F, 9.5F, 9.2F, 9.5F}, {-3.5F, -9.5F, -3.5F, 7F, 0.7F, 8F},
            {-3F, -7.5F, 4.75F, 6F, 6F, 1F}, {-2F, -6.5F, 5.75F, 4F, 4F, 1F},
            {-3F, -2F, -5.8F, 6F, 2.2F, 1.1F}, {-5.2F, -5F, -1F, 0.5F, 3F, 3F}, {4.7F, -5F, -1F, 0.5F, 3F, 3F}});
    private static final ModelPart CB_VISOR = bake(new float[][]{{-3.8F, -5.2F, -5F, 7.6F, 1.4F, 0.3F}});
    // Дуги по бокам: середина у шлема, концы изогнуты вперёд
    private static final ModelPart CB_LIMBS = bake(limbs(new float[][]{ // y, высота, z
            {-4.5F, 2F, -2F}, {-6F, 1.5F, -2.8F}, {-2.5F, 1.5F, -2.8F}, {-7.4F, 1.4F, -3.9F},
            {-1F, 1.4F, -3.9F}, {-8.7F, 1.3F, -5.3F}, {0.4F, 1.3F, -5.3F}}));
    private static final ModelPart CB_STRINGS = bake(new float[][]{
            {-5.35F, -8.2F, -5.2F, 0.2F, 9.4F, 0.2F}, {5.15F, -8.2F, -5.2F, 0.2F, 9.4F, 0.2F}});
    private static final ModelPart CB_RAIL = bake(new float[][]{
            {-0.9F, -10.3F, -10F, 1.8F, 0.8F, 14F}, {-1.3F, -10.3F, -1F, 2.6F, 0.8F, 2F}});
    private static final ModelPart CB_BOLT = bake(new float[][]{
            {-0.3F, -10.9F, -12F, 0.6F, 0.6F, 11F}, {-0.8F, -10.9F, -13F, 1.6F, 0.6F, 1F},
            {-0.3F, -10.9F, -14F, 0.6F, 0.6F, 1F}});

    private static float[][] limbs(float[][] steps) {
        float[][] boxes = new float[steps.length * 2][];
        for (int i = 0; i < steps.length; i++) {
            float[] s = steps[i];
            boxes[i * 2] = new float[]{-5.7F, s[0], s[2], 0.95F, s[1], 1.4F};
            boxes[i * 2 + 1] = new float[]{4.75F, s[0], s[2], 0.95F, s[1], 1.4F};
        }
        return boxes;
    }

    // Катана: накладка до формы, клинок из лба, фуражка, изогнутые клинки
    private static final ModelPart BRACER = bake(new float[][]{{-1.4F, 4F, -2.5F, 4.8F, 5F, 5F}});
    private static final ModelPart BRACER_SLIM = bake(new float[][]{{-1.4F, 4F, -2.5F, 3.8F, 5F, 5F}});
    private static final ModelPart CAP = bake(new float[][]{
            {-4.7F, -9.6F, -4.7F, 9.4F, 2.2F, 9.4F}, {-4.2F, -7.6F, -7.2F, 8.4F, 0.6F, 2.6F}});
    private static final ModelPart CAP_BADGE = bake(new float[][]{{-1F, -9.2F, -4.9F, 2F, 1.4F, 0.3F}});
    private static final ModelPart HEAD_BLADE = bake(new float[][]{
            {-0.3F, -6.2F, -17F, 0.6F, 1.3F, 13F}, {-0.3F, -6.2F, -18.5F, 0.6F, 0.8F, 1.5F}});
    private static final ModelPart HEAD_EDGE = bake(new float[][]{{-0.2F, -4.9F, -17F, 0.4F, 0.4F, 13F}});
    private static final ModelPart[] KATANA_RIGHT_WIDE = curved(-1F);
    private static final ModelPart[] KATANA_RIGHT_SLIM = curved(-0.5F);
    private static final ModelPart[] KATANA_LEFT_WIDE = curved(1F);
    private static final ModelPart[] KATANA_LEFT_SLIM = curved(0.5F);

    /** Изогнутый клинок из центра предплечья: воронёное тело и светлая кромка. */
    private static ModelPart[] curved(float center) {
        float[][] steps = { // y, длина, z, толщина по z
                {4F, 6F, -0.9F, 1.8F}, {10F, 4F, -1.3F, 1.8F}, {14F, 3F, -2F, 1.7F},
                {17F, 3F, -2.8F, 1.6F}, {20F, 2F, -3.4F, 1.1F}};
        float[][] blade = new float[steps.length][];
        float[][] edge = new float[steps.length][];
        for (int i = 0; i < steps.length; i++) {
            float[] s = steps[i];
            blade[i] = new float[]{center - 0.35F, s[0], s[2], 0.7F, s[1], s[3]};
            edge[i] = new float[]{center - 0.2F, s[0], s[2] + s[3], 0.4F, s[1], 0.4F};
        }
        return new ModelPart[]{bake(blade), bake(edge)};
    }

    private static void katana(PoseStack pose, VertexConsumer out, int light, ModelPart arm, ModelPart[] parts) {
        draw(pose, out, light, arm, parts[0], 0x363C48);
        draw(pose, out, light, arm, parts[1], 0xD0D8E4);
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
            case KATANA -> katana(pose, out, light, arm,
                    right ? (slim ? KATANA_RIGHT_SLIM : KATANA_RIGHT_WIDE)
                            : (slim ? KATANA_LEFT_SLIM : KATANA_LEFT_WIDE));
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
                case BLOOD -> draw(pose, out, light, model.head, SMALL_HORNS, 0xB0101E);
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
        } else if (data.getHybridType() == HybridType.BLOOD) {
            boolean slim = "slim".equals(player.getModelName());
            draw(pose, out, light, model.head, BIG_HORNS, 0xB0101E);
            draw(pose, out, light, model.head, HORN_TIPS, 0x4A0008);
            draw(pose, out, light, model.rightArm, slim ? SPIKES_RIGHT_SLIM : SPIKES_RIGHT_WIDE, 0x8A0814);
            draw(pose, out, light, model.leftArm, slim ? SPIKES_LEFT_SLIM : SPIKES_LEFT_WIDE, 0x8A0814);
        } else if (data.getHybridType() == HybridType.KATANA) {
            boolean slim = "slim".equals(player.getModelName());
            draw(pose, out, light, model.head, CAP, 0x17161B);
            draw(pose, out, light, model.head, CAP_BADGE, 0xC9B458);
            draw(pose, out, light, model.head, HEAD_BLADE, 0x363C48);
            draw(pose, out, light, model.head, HEAD_EDGE, 0xD0D8E4);
            katana(pose, out, light, model.rightArm, slim ? KATANA_RIGHT_SLIM : KATANA_RIGHT_WIDE);
            katana(pose, out, light, model.leftArm, slim ? KATANA_LEFT_SLIM : KATANA_LEFT_WIDE);
        } else if (data.getHybridType() == HybridType.CROSSBOW) {
            draw(pose, out, light, model.head, CB_HELMET, 0x25242B);
            draw(pose, out, FULL_BRIGHT, model.head, CB_VISOR, 0xFF3A30);
            draw(pose, out, light, model.head, CB_LIMBS, 0x4A4552);
            draw(pose, out, light, model.head, CB_STRINGS, 0xD8D8D0);
            draw(pose, out, light, model.head, CB_RAIL, 0x3A3A44);
            draw(pose, out, light, model.head, CB_BOLT, 0xC4C9D0);
            boolean slim = "slim".equals(player.getModelName());
            gauntlet(pose, out, light, model.rightArm, slim ? CB_RIGHT_SLIM : CB_RIGHT_WIDE, 0x25242B, 0x4A4552, 0xC4C9D0);
            gauntlet(pose, out, light, model.leftArm, slim ? CB_LEFT_SLIM : CB_LEFT_WIDE, 0x25242B, 0x4A4552, 0xC4C9D0);
        } else if (data.getHybridType() == HybridType.BOMB) {
            draw(pose, out, light, model.head, HELMET, 0x2B2E34);
            draw(pose, out, light, model.head, BANDS, 0x9AA1AB);
            draw(pose, out, FULL_BRIGHT, model.head, VENTS, 0xFF5A18);
            draw(pose, out, light, model.head, NECK, 0x6D737C);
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
