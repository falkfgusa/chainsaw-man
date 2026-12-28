package com.example.chainsawmanmod.client.render;
import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.entity.MasterHunterEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public class MasterHunterModel extends GeoModel<MasterHunterEntity> {
 public static final ResourceLocation GEO=new ResourceLocation(ChainsawManMod.MOD_ID,"geo/master_hunter.geo.json"), TEX=new ResourceLocation(ChainsawManMod.MOD_ID,"textures/entity/master_hunter.png"), ANIM=new ResourceLocation(ChainsawManMod.MOD_ID,"animations/master_hunter.animation.json");
 public ResourceLocation getModelResource(MasterHunterEntity e){return GEO;} public ResourceLocation getTextureResource(MasterHunterEntity e){return TEX;} public ResourceLocation getAnimationResource(MasterHunterEntity e){return ANIM;}
}
