package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.DevilPetEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class DevilPetModel extends EntityModel<DevilPetEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation(ChainsawManMod.MOD_ID, "devil_pet"), "main");
    private static final String[] LEGS = {"leg_fr", "leg_fl", "leg_br", "leg_bl"};

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart[] legs = new ModelPart[4];

    public DevilPetModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        for (int i = 0; i < 4; i++) {
            legs[i] = root.getChild(LEGS[i]);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -2.5F, -4F, 6F, 5F, 8F), PartPose.offset(0F, 18.5F, 0F));

        // Морда с плоским клинком сверху
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-3F, -3F, -4F, 6F, 5F, 5F)
                .texOffs(24, 14).addBox(-2F, 0F, -6F, 4F, 2F, 2F)
                .texOffs(32, 20).addBox(-3F, -5F, -2F, 2F, 2F, 1F)
                .texOffs(32, 20).addBox(1F, -5F, -2F, 2F, 2F, 1F)
                .texOffs(0, 26).addBox(-0.5F, -2F, -11F, 1F, 2F, 7F)
                .texOffs(24, 20).addBox(-0.5F, -3F, -10F, 1F, 1F, 1F)
                .texOffs(24, 20).addBox(-0.5F, -3F, -8F, 1F, 1F, 1F)
                .texOffs(24, 20).addBox(-0.5F, -3F, -6F, 1F, 1F, 1F), PartPose.offset(0F, 17F, -4F));

        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(40, 8).addBox(-1F, -1F, 0F, 2F, 2F, 4F), PartPose.offset(0F, 17F, 4F));

        float[][] offsets = {{-2F, -3F}, {2F, -3F}, {-2F, 3F}, {2F, 3F}};
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild(LEGS[i], CubeListBuilder.create()
                    .texOffs(40, 0).addBox(-1F, 0F, -1F, 2F, 3F, 2F),
                    PartPose.offset(offsets[i][0], 21F, offsets[i][1]));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(DevilPetEntity pet, float limbSwing, float limbSwingAmount, float age,
                          float headYaw, float headPitch) {
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        tail.xRot = 0.5F;
        tail.yRot = Mth.sin(age * 0.3F) * 0.4F;
        boolean sitting = pet.isInSittingPose();
        for (int i = 0; i < 4; i++) {
            float phase = i == 0 || i == 3 ? 0F : Mth.PI;
            legs[i].xRot = sitting ? -1.4F : Mth.cos(limbSwing * 0.66F + phase) * 1.2F * limbSwingAmount;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        root.render(pose, vc, light, overlay, red, green, blue, alpha);
    }
}
