package com.example.chainsawmanmod.loot;

import com.example.chainsawmanmod.ModConfigs;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;

/** Глобальный модификатор: контракт Первоклассного Охотника в редких структурах. */
public class MasterHunterLootModifier extends LootModifier {
    private static final Set<String> STANDARD_TABLES = Set.of(
            "chests/simple_dungeon", "chests/stronghold_library", "chests/stronghold_corridor",
            "chests/stronghold_crossing", "chests/nether_bridge", "chests/desert_pyramid",
            "chests/jungle_temple", "chests/igloo_chest", "chests/woodland_mansion",
            "chests/shipwreck_treasure", "chests/buried_treasure");
    public static final Supplier<Codec<MasterHunterLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.create(instance -> codecStart(instance)
                    .and(ForgeRegistries.ITEMS.getCodec().fieldOf("item").forGetter(m -> m.item))
                    .and(Codec.FLOAT.fieldOf("standard_chance").forGetter(m -> m.standardChance))
                    .and(Codec.FLOAT.fieldOf("ancient_city_chance").forGetter(m -> m.ancientCityChance))
                    .apply(instance, MasterHunterLootModifier::new)));

    private final Item item;
    private final float standardChance;
    private final float ancientCityChance;

    public MasterHunterLootModifier(LootItemCondition[] conditions, Item item,
                                    float standardChance, float ancientCityChance) {
        super(conditions);
        this.item = item;
        this.standardChance = standardChance;
        this.ancientCityChance = ancientCityChance;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        ResourceLocation table = context.getQueriedLootTableId();
        if (!"minecraft".equals(table.getNamespace())) return generatedLoot;
        float chance = "chests/ancient_city".equals(table.getPath()) ? ancientCityChance
                : STANDARD_TABLES.contains(table.getPath()) ? standardChance : 0.0F;
        if (chance > 0.0F && context.getRandom().nextFloat() < chance * ModConfigs.loot()) {
            generatedLoot.add(new ItemStack(item));
        }
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
