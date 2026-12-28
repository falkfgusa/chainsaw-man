package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.MasterHunterEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class MasterHunterRenderer extends MobRenderer<MasterHunterEntity, PlayerModel<MasterHunterEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/master_hunter.png");

    public MasterHunterRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.45F);
        model.hat.visible = true;
        model.jacket.visible = true;
        model.leftSleeve.visible = true;
        model.rightSleeve.visible = true;
        model.leftPants.visible = true;
        model.rightPants.visible = true;
        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        addLayer(new MasterHunterGearLayer(this, context.bakeLayer(MasterHunterGearLayer.LAYER)));
    }

    @Override
    public void render(MasterHunterEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        model.rightArmPose = entity.getMainHandItem().isEmpty()
                ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @Override
    protected void scale(MasterHunterEntity entity, PoseStack pose, float partialTick) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public ResourceLocation getTextureLocation(MasterHunterEntity entity) {
        return TEXTURE;
    }
}
