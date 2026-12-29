package com.example.chainsawmanmod.event;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Справочник выдаётся один раз при первом входе. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GuideEvents {
    private static final String GIVEN = ChainsawManMod.MOD_ID + "_guide_given";

    private GuideEvents() {
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (player.level().isClientSide || persisted.getBoolean(GIVEN)) {
            return;
        }
        persisted.putBoolean(GIVEN, true);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        ItemStack book = new ItemStack(ModItems.BUREAU_GUIDE.get());
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
    }
}
