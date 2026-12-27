package com.example.chainsawmanmod.client.render;

import com.example.chainsawmanmod.ChainsawManMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DevilPartModel extends GeoModel<DevilPart> {
    public static final ResourceLocation TEXTURE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/entity/devil_form.png");
    private static final ResourceLocation ANIMATION =
            new ResourceLocation(ChainsawManMod.MOD_ID, "animations/devil_form.animation.json");

    @Override
    public ResourceLocation getModelResource(DevilPart part) {
        return new ResourceLocation(ChainsawManMod.MOD_ID, "geo/" + part.name() + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(DevilPart part) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(DevilPart part) {
        return ANIMATION;
    }
}
