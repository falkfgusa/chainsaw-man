package com.example.chainsawmanmod.event;

import com.example.chainsawmanmod.ModConfigs;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.registry.ModItems;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Контракты в сундуках данжей и крепостей: по 5% на каждый. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LootEvents {
    private static final Set<String> CHESTS = Set.of("chests/simple_dungeon", "chests/stronghold_library",
            "chests/stronghold_corridor", "chests/stronghold_crossing", "chests/nether_bridge");

    private LootEvents() {
    }

    @SubscribeEvent
    public static void loot(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        if (!name.getNamespace().equals("minecraft")) return;
        if (CHESTS.contains(name.getPath())) {
            event.getTable().addPool(LootPool.lootPool().name(ChainsawManMod.MOD_ID + "_contracts")
                    .add(LootItem.lootTableItem(ModItems.FOX_CONTRACT.get()).setWeight(1))
                    .add(LootItem.lootTableItem(ModItems.FUTURE_CONTRACT.get()).setWeight(1))
                    .when(LootItemRandomChanceCondition.randomChance(Math.min(1F, 0.1F * ModConfigs.loot())))
                    .build());
        }
    }
}
