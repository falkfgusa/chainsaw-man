package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.ChainsawManMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModKeyMappings {
    private static final String CATEGORY = "key.categories." + ChainsawManMod.MOD_ID;

    public static final KeyMapping TRANSFORM = create("transform", GLFW.GLFW_KEY_R);
    public static final KeyMapping DASH = create("dash", GLFW.GLFW_KEY_V);
    public static final KeyMapping GRAPPLE = create("grapple", GLFW.GLFW_KEY_G);
    public static final KeyMapping FOX = create("fox_contract", GLFW.GLFW_KEY_C);

    private ModKeyMappings() {
    }

    private static KeyMapping create(String name, int key) {
        return new KeyMapping("key." + ChainsawManMod.MOD_ID + "." + name,
                KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, key, CATEGORY);
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TRANSFORM);
        event.register(DASH);
        event.register(GRAPPLE);
        event.register(FOX);
    }
}
