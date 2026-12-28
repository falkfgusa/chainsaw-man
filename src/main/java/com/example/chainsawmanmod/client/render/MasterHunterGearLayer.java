package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.MasterHunterEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/** Объёмные детали поверх скелета игрока: воротник, фляга, ножны. Крепятся к body. */
public class MasterHunterGearLayer extends RenderLayer<MasterHunterEntity, PlayerModel<MasterHunterEntity>> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation(ChainsawManMod.MOD_ID, "master_hunter_gear"), "main");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/master_hunter.png");

    private final ModelPart gear;

    public MasterHunterGearLayer(RenderLayerParent<MasterHunterEntity, PlayerModel<MasterHunterEntity>> parent,
                                 ModelPart root) {
        super(parent);
        this.gear = root;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // UV берутся с самого скина: тёмные пиксели костюма и серебристые пиксели волос (как металл).
        // CubeDeformation меняет толщину, не сдвигая UV.

        // Стоячий воротник: спинка, два борта и перемычка к спине
        root.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(24, 56).addBox(-5F, -3F, 4.5F, 10F, 4F, 1F)
                .texOffs(40, 20).addBox(-5.5F, -2F, -2.5F, 1F, 3F, 7F)
                .texOffs(40, 20).addBox(4.5F, -2F, -2.5F, 1F, 3F, 7F)
                .texOffs(21, 57).addBox(-4.5F, 0F, 2.375F, 9F, 1F, 2F, new CubeDeformation(0.125F)),
                PartPose.ZERO);

        // Фляга на правом бедре (отрицательный X модели): корпус, крышка, ремешок
        root.addOrReplaceChild("flask", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-5.5F, 11F, -1.75F, 1F, 5F, 3F, new CubeDeformation(0.25F))
                .texOffs(24, 10).addBox(-5.5F, 9.75F, -0.75F, 1F, 1F, 1F)
                .texOffs(4, 28).addBox(-5.5F, 13F, -1.75F, 1F, 1F, 3F, new CubeDeformation(0.375F)),
                PartPose.ZERO);

        // Ножны на левом бедре с лёгким наклоном назад, с металлической оковкой
        root.addOrReplaceChild("sheath", CubeListBuilder.create()
                .texOffs(7, 23).addBox(-0.5F, 0F, -1F, 1F, 7F, 2F, new CubeDeformation(0.25F))
                .texOffs(26, 9).addBox(-0.5F, -0.25F, -1F, 1F, 1F, 2F, new CubeDeformation(0.4F))
                .texOffs(26, 9).addBox(-0.5F, 6.25F, -1F, 1F, 1F, 2F, new CubeDeformation(0.4F)),
                PartPose.offsetAndRotation(5F, 11F, 0F, 0.3F, 0F, 0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, MasterHunterEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) {
            return;
        }
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        gear.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light,
                LivingEntityRenderer.getOverlayCoords(entity, 0F));
        pose.popPose();
    }
}
