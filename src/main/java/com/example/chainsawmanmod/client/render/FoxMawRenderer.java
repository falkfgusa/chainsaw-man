package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.FoxMawEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Полупрозрачная белая лисья пасть, поднимается и смыкает челюсти. */
public class FoxMawRenderer extends EntityRenderer<FoxMawEntity> {
    private static final ResourceLocation WHITE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/white.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    private final ModelPart maw = createMaw();
    private final ModelPart eyes = createEyes();

    public FoxMawRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static ModelPart createMaw() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        CubeListBuilder upper = CubeListBuilder.create()
                .addBox(-8F, -7F, -10F, 16F, 7F, 10F)   // лоб
                .addBox(-5F, -4F, -22F, 10F, 4F, 12F)   // морда
                .addBox(-8F, -14F, -4F, 4F, 7F, 2F)     // уши
                .addBox(4F, -14F, -4F, 4F, 7F, 2F);
        CubeListBuilder lower = CubeListBuilder.create()
                .addBox(-7F, 0F, -10F, 14F, 3F, 10F)
                .addBox(-4F, 0F, -20F, 8F, 3F, 10F);
        for (int i = 0; i < 4; i++) {
            float z = -21F + i * 3F;
            upper.addBox(-5F, 0F, z, 1F, 3F, 1F).addBox(4F, 0F, z, 1F, 3F, 1F);
            lower.addBox(-4F, -3F, z + 2F, 1F, 3F, 1F).addBox(3F, -3F, z + 2F, 1F, 3F, 1F);
        }
        root.addOrReplaceChild("upper", upper, PartPose.offset(0F, -8F, 10F));
        root.addOrReplaceChild("lower", lower, PartPose.offset(0F, -8F, 10F));
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }

    private static ModelPart createEyes() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("eyes", CubeListBuilder.create()
                .addBox(-6F, -5F, -10.3F, 3F, 1F, 1F)
                .addBox(3F, -5F, -10.3F, 3F, 1F, 1F), PartPose.offset(0F, -8F, 10F));
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }

    @Override
    public void render(FoxMawEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        float age = entity.tickCount + partialTick;
        // Открыта до 10-го тика, захлопывается к 14-му
        float open = 0.9F * (1F - Mth.clamp((age - 10F) / (FoxMawEntity.BITE_TICK - 10F), 0F, 1F));
        float alpha = 0.7F * Mth.clamp(Math.min(age / 5F, (26F - age) / 6F), 0F, 1F);
        maw.getChild("upper").xRot = -open;
        maw.getChild("lower").xRot = open * 0.5F;
        eyes.getChild("eyes").xRot = -open;

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180F - entity.getYRot()));
        pose.scale(-2.5F, -2.5F, 2.5F);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(WHITE));
        maw.render(pose, vc, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.95F, 0.97F, 1F, alpha);
        eyes.render(pose, vc, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.9F, 0.1F, 0.1F, alpha);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(FoxMawEntity entity) {
        return WHITE;
    }
}
