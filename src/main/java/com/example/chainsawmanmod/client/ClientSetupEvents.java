package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.client.render.HybridLayer;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.client.render.BloodOrbRenderer;
import com.example.chainsawmanmod.client.render.ChainsawLayer;
import com.example.chainsawmanmod.client.render.DevilPetModel;
import com.example.chainsawmanmod.client.render.DevilPetRenderer;
import com.example.chainsawmanmod.client.render.FoxMawRenderer;
import com.example.chainsawmanmod.client.render.MasterHunterGearLayer;
import com.example.chainsawmanmod.client.render.MasterHunterRenderer;
import com.example.chainsawmanmod.registry.ModEntities;
import com.example.chainsawmanmod.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetupEvents {
    private ClientSetupEvents() {
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BLOOD_ORB.get(), BloodOrbRenderer::new);
        event.registerEntityRenderer(ModEntities.DEVIL_PET.get(), DevilPetRenderer::new);
        event.registerEntityRenderer(ModEntities.FOX_MAW.get(), FoxMawRenderer::new);
        event.registerEntityRenderer(ModEntities.MASTER_HUNTER.get(), MasterHunterRenderer::new);
    }

    @SubscribeEvent
    public static void layerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DevilPetModel.LAYER, DevilPetModel::createLayer);
        event.registerLayerDefinition(MasterHunterGearLayer.LAYER, MasterHunterGearLayer::createLayer);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "blood_bar", BloodHudOverlay.OVERLAY);
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "contract_slots", ContractHudOverlay.SLOTS);
        event.registerBelowAll("contract_darkness", ContractHudOverlay.DARKNESS);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.CONTRACTS.get(), ContractScreen::new));
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new ChainsawLayer(renderer));
                renderer.addLayer(new HybridLayer(renderer));
            }
        }
    }
}
