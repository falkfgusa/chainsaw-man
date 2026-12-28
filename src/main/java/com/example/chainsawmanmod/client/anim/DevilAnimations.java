package com.example.chainsawmanmod.client.anim;

import com.example.chainsawmanmod.ChainsawManMod;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import javax.annotation.Nullable;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Регистрирует слой playerAnimator и даёт к нему доступ. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DevilAnimations {
    private static final ResourceLocation LAYER = new ResourceLocation(ChainsawManMod.MOD_ID, "devil");

    private DevilAnimations() {
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PlayerAnimationFactory.ANIMATION_DATA_FACTORY
                .registerFactory(LAYER, 1000, DevilAnimation::new));
    }

    @Nullable
    public static DevilAnimation get(AbstractClientPlayer player) {
        IAnimation animation = PlayerAnimationAccess.getPlayerAssociatedData(player).get(LAYER);
        return animation instanceof DevilAnimation devil ? devil : null;
    }
}
