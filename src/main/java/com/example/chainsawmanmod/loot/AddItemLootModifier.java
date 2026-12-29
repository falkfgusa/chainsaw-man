package com.example.chainsawmanmod.loot;

import com.example.chainsawmanmod.ModConfigs;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;

/** Добавляет предмет с шансом в перечисленные ванильные таблицы лута. */
public class AddItemLootModifier extends LootModifier {
    public static final Supplier<Codec<AddItemLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.create(instance -> codecStart(instance)
                    .and(ForgeRegistries.ITEMS.getCodec().fieldOf("item").forGetter(m -> m.item))
                    .and(Codec.FLOAT.fieldOf("chance").forGetter(m -> m.chance))
                    .and(Codec.STRING.listOf().fieldOf("tables").forGetter(m -> m.tables))
                    .apply(instance, AddItemLootModifier::new)));

    private final Item item;
    private final float chance;
    private final List<String> tables;

    public AddItemLootModifier(LootItemCondition[] conditions, Item item, float chance, List<String> tables) {
        super(conditions);
        this.item = item;
        this.chance = chance;
        this.tables = tables;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (tables.contains(context.getQueriedLootTableId().toString())
                && context.getRandom().nextFloat() < chance * ModConfigs.loot()) {
            generatedLoot.add(new ItemStack(item));
        }
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
