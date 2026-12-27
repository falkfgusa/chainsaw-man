package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.DevilPetEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DevilPetRenderer extends MobRenderer<DevilPetEntity, DevilPetModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/devil_pet.png");

    public DevilPetRenderer(EntityRendererProvider.Context context) {
        super(context, new DevilPetModel(context.bakeLayer(DevilPetModel.LAYER)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(DevilPetEntity pet) {
        return TEXTURE;
    }
}
