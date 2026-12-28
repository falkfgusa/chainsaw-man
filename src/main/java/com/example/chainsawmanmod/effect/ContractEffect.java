package com.example.chainsawmanmod.effect;

import com.example.chainsawmanmod.capability.DevilContract;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Эффект контракта: штраф к максимальному здоровью (бонусы добавятся на этапе 9).
 * Молоком не снимается.
 */
public class ContractEffect extends MobEffect {
    private ContractEffect(String key, double health, int color) {
        super(MobEffectCategory.NEUTRAL, color);
        UUID id = UUID.nameUUIDFromBytes(("chainsawmanmod:" + key).getBytes(StandardCharsets.UTF_8));
        addAttributeModifier(Attributes.MAX_HEALTH, id.toString(), health, AttributeModifier.Operation.ADDITION);
        if ("master_hunter_contract".equals(key)) {
            addAttributeModifier(Attributes.MOVEMENT_SPEED,
                    UUID.nameUUIDFromBytes("chainsawmanmod:master_speed".getBytes(StandardCharsets.UTF_8)).toString(),
                    0.25, AttributeModifier.Operation.MULTIPLY_TOTAL);
            addAttributeModifier(Attributes.ATTACK_SPEED,
                    UUID.nameUUIDFromBytes("chainsawmanmod:master_attack_speed".getBytes(StandardCharsets.UTF_8)).toString(),
                    0.20, AttributeModifier.Operation.MULTIPLY_TOTAL);
            addAttributeModifier(Attributes.ATTACK_DAMAGE,
                    UUID.nameUUIDFromBytes("chainsawmanmod:master_damage".getBytes(StandardCharsets.UTF_8)).toString(),
                    4.0, AttributeModifier.Operation.ADDITION);
        }
    }

    public static ContractEffect of(DevilContract contract) {
        return new ContractEffect(contract.id(), -contract.price(), 0x7A1018);
    }

    /** Отдача: уровень эффекта + 1 = сколько HP отнято. */
    public static ContractEffect recoil() {
        return new ContractEffect("contract_recoil", -1.0, 0x2A2030);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return new ArrayList<>();
    }
}
