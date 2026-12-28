package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.ChainsawManMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Приталенная модель брони Бюро: тоньше ванильной (1.0 / 0.5). */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BureauArmorModels {
    private static final ModelLayerLocation OUTER = new ModelLayerLocation(
            new ResourceLocation(ChainsawManMod.MOD_ID, "bureau_armor"), "outer");
    private static final ModelLayerLocation INNER = new ModelLayerLocation(
            new ResourceLocation(ChainsawManMod.MOD_ID, "bureau_armor"), "inner");

    private static HumanoidModel<LivingEntity> outer;
    private static HumanoidModel<LivingEntity> inner;

    private BureauArmorModels() {
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(OUTER, () -> create(0.3F));
        event.registerLayerDefinition(INNER, () -> create(0.27F));
    }

    private static LayerDefinition create(float deformation) {
        return LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(deformation), 0.0F), 64, 32);
    }

    public static HumanoidModel<LivingEntity> get(EquipmentSlot slot) {
        if (slot == EquipmentSlot.LEGS) {
            if (inner == null) {
                inner = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(INNER));
            }
            return inner;
        }
        if (outer == null) {
            outer = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(OUTER));
        }
        return outer;
    }
}
