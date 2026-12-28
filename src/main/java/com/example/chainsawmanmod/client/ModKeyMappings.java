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
    public static final KeyMapping SLOT_1 = create("contract_slot_1", GLFW.GLFW_KEY_C);
    public static final KeyMapping SLOT_2 = create("contract_slot_2", GLFW.GLFW_KEY_X);
    public static final KeyMapping SLOTS = create("contract_menu", GLFW.GLFW_KEY_K);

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
        event.register(SLOT_1);
        event.register(SLOT_2);
        event.register(SLOTS);
    }
}
