package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.ChainsawManMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** 3D-цепь гарпуна из металлических звеньев. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ChainRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/chain_link.png");
    private static final double LINK_STEP = 0.2;
    private static final int MAX_AGE = 40;
    private static final ModelPart LINK = createLink();
    private static final Map<Integer, Chain> CHAINS = new HashMap<>();

    private static final class Chain {
        final int targetId;
        final Vec3 anchor;
        int age;

        Chain(int targetId, Vec3 anchor) {
            this.targetId = targetId;
            this.anchor = anchor;
        }
    }

    private ChainRenderer() {
    }

    static void start(int playerId, int targetId, Vec3 anchor) {
        CHAINS.put(playerId, new Chain(targetId, anchor));
    }

    static void stop(int playerId) {
        CHAINS.remove(playerId);
    }

    /** Прямоугольное кольцо 3x5 пикселей толщиной 1. */
    private static ModelPart createLink() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("link", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -2.5F, -0.5F, 1F, 5F, 1F)
                .addBox(0.5F, -2.5F, -0.5F, 1F, 5F, 1F)
                .addBox(-0.5F, -2.5F, -0.5F, 1F, 1F, 1F)
                .addBox(-0.5F, 1.5F, -0.5F, 1F, 1F, 1F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (Minecraft.getInstance().level == null) {
            CHAINS.clear();
        } else if (!Minecraft.getInstance().isPaused()) {
            CHAINS.values().removeIf(chain -> ++chain.age > MAX_AGE); // страховка от потерянного пакета
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || level == null || CHAINS.isEmpty()) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        RenderType type = RenderType.entityCutoutNoCull(TEXTURE);
        VertexConsumer vc = buffers.getBuffer(type);

        for (Map.Entry<Integer, Chain> entry : CHAINS.entrySet()) {
            if (!(level.getEntity(entry.getKey()) instanceof Player player)) {
                continue;
            }
            Chain chain = entry.getValue();
            Vec3 end = chain.anchor;
            if (chain.targetId >= 0) {
                Entity target = level.getEntity(chain.targetId);
                if (target == null) {
                    continue;
                }
                end = target.getPosition(partial).add(0, target.getBbHeight() * 0.5, 0);
            }
            Vec3 start = hand(player, partial, camera);
            // За первые 3 тика цепь долетает до цели
            Vec3 line = end.subtract(start).scale(Math.min(1F, (chain.age + partial) / 3F));
            double length = line.length();
            if (length < 0.1) {
                continue;
            }
            Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(0F, 1F, 0F),
                    line.normalize().toVector3f());
            int links = (int) (length / LINK_STEP);
            for (int i = 0; i <= links; i++) {
                Vec3 at = start.add(line.scale((i * LINK_STEP) / length));
                pose.pushPose();
                pose.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
                pose.mulPose(rotation);
                if (i % 2 == 1) {
                    pose.mulPose(new Quaternionf().rotationY(Mth.HALF_PI)); // соседние звенья крест-накрест
                }
                LINK.render(pose, vc, LevelRenderer.getLightColor(level, BlockPos.containing(at)),
                        OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
        buffers.endBatch(type);
    }

    /** Точка у предплечья: от первого лица внизу справа, иначе у вытянутой правой руки. */
    private static Vec3 hand(Player player, float partial, Vec3 camera) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 look = player.getViewVector(partial);
        boolean firstPerson = player == mc.player && mc.options.getCameraType().isFirstPerson();
        float yaw = (firstPerson ? player.getViewYRot(partial)
                : Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot)) * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        if (firstPerson) {
            return camera.add(look.scale(0.6)).add(right.scale(0.3)).add(0, -0.25, 0);
        }
        return player.getPosition(partial).add(0, player.isCrouching() ? 1.1 : 1.38, 0)
                .add(right.scale(0.32)).add(look.scale(0.55));
    }
}
