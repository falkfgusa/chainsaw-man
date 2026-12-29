package com.example.chainsawmanmod.command;

import com.example.chainsawmanmod.capability.HybridType;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.ModNetwork;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Consumer;

/** Отладочная команда /chainsawman (нужны права оператора). */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModCommands {
    private ModCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> contract = Commands.literal("contract");
        for (DevilContract type : DevilContract.values()) {
            contract.then(Commands.literal(type.id())
                    .then(Commands.argument("value", BoolArgumentType.bool())
                            .executes(ctx -> update(ctx, data ->
                                    data.setContract(type, new ItemStack(ForgeRegistries.ITEMS.getValue(
                                    new ResourceLocation(ChainsawManMod.MOD_ID, type.id()))),
                                    BoolArgumentType.getBool(ctx, "value"))))));
        }

        LiteralArgumentBuilder<CommandSourceStack> hybrid = Commands.literal("hybrid");
        for (HybridType type : HybridType.values()) {
            hybrid.then(Commands.literal(type.id())
                    .executes(ctx -> update(ctx, data -> data.setHybridType(type))));
        }
        hybrid.then(Commands.literal("true").executes(ctx -> update(ctx, data -> data.setHybrid(true))));
        hybrid.then(Commands.literal("false").executes(ctx -> update(ctx, data -> data.setHybrid(false))));

        event.getDispatcher().register(Commands.literal("chainsawman")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("status").executes(ctx -> update(ctx, data -> {})))
                .then(hybrid)
                .then(Commands.literal("blood")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, 250))
                                .executes(ctx -> update(ctx, data ->
                                        data.setBlood(IntegerArgumentType.getInteger(ctx, "amount"))))))
                .then(contract));
    }

    private static Component status(PlayerDevilData data) {
        MutableComponent contracts = Component.empty();
        for (DevilContract type : DevilContract.values()) {
            if (data.hasContract(type)) {
                if (!contracts.getSiblings().isEmpty()) {
                    contracts.append(", ");
                }
                contracts.append(Component.translatable("item." + ChainsawManMod.MOD_ID + "." + type.id()));
            }
        }
        if (contracts.getSiblings().isEmpty()) {
            contracts.append(Component.literal("-"));
        }
        String prefix = "command." + ChainsawManMod.MOD_ID + ".";
        return Component.translatable(prefix + "status",
                Component.translatable("hybrid." + ChainsawManMod.MOD_ID + "." + data.getHybridType().id()),
                Component.translatable(prefix + (data.isTransformed() ? "yes" : "no")),
                data.getBlood(), contracts);
    }

    private static int update(CommandContext<CommandSourceStack> ctx, Consumer<PlayerDevilData> change)
            throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
            change.accept(data);
            ModNetwork.sync(player);
            Component status = status(data);
            ctx.getSource().sendSuccess(() -> status, false);
        });
        return 1;
    }
}
