package com.example.chainsawmanmod.command;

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
                                    data.setContract(type, BoolArgumentType.getBool(ctx, "value"))))));
        }

        event.getDispatcher().register(Commands.literal("chainsawman")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("status").executes(ctx -> update(ctx, data -> {})))
                .then(Commands.literal("hybrid")
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(ctx -> update(ctx, data ->
                                        data.setHybrid(BoolArgumentType.getBool(ctx, "value"))))))
                .then(Commands.literal("blood")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, PlayerDevilData.MAX_BLOOD))
                                .executes(ctx -> update(ctx, data ->
                                        data.setBlood(IntegerArgumentType.getInteger(ctx, "amount"))))))
                .then(contract));
    }

    private static int update(CommandContext<CommandSourceStack> ctx, Consumer<PlayerDevilData> change)
            throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
            change.accept(data);
            ModNetwork.sync(player);
            String status = data.serializeNBT().toString();
            ctx.getSource().sendSuccess(() -> Component.literal(status), false);
        });
        return 1;
    }
}
