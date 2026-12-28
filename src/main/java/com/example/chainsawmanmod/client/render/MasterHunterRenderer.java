package com.example.chainsawmanmod.client.render;
import com.example.chainsawmanmod.entity.MasterHunterEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public class MasterHunterRenderer extends GeoEntityRenderer<MasterHunterEntity> { public MasterHunterRenderer(EntityRendererProvider.Context ctx){super(ctx,new MasterHunterModel()); this.shadowRadius=.45F;} }
