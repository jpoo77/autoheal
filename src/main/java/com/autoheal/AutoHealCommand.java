package com.autoheal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class AutoHealCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("autoheal")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("status").executes(ctx -> status(ctx.getSource())))
                .then(Commands.literal("on").executes(ctx -> setSelf(ctx.getSource(), true)))
                .then(Commands.literal("off").executes(ctx -> setSelf(ctx.getSource(), false)))
                .then(Commands.literal("reload").requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            AutoHealMod.config = AutoHealConfig.load();
                            ctx.getSource().sendSuccess(() -> Component.literal("[AutoHeal] Config recargada."), true);
                            return 1;
                        }))
                .then(Commands.literal("server").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("on").executes(ctx -> setServer(ctx.getSource(), true)))
                        .then(Commands.literal("off").executes(ctx -> setServer(ctx.getSource(), false)))));
    }

    private static int status(CommandSourceStack src) {
        AutoHealConfig c = AutoHealMod.config;
        boolean self = true;
        if (src.getEntity() != null) {
            self = !c.disabledPlayers.contains(src.getEntity().getUUID().toString());
        }
        String msg = "[AutoHeal] Servidor: " + (c.enabled ? "ACTIVO" : "DESACTIVADO")
                + " | Tú: " + (self ? "activo" : "desactivado")
                + " | Curación cada " + c.intervalSeconds + " s";
        src.sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    private static int setSelf(CommandSourceStack src, boolean on) throws CommandSyntaxException {
        String id = src.getPlayerOrException().getUUID().toString();
        if (on) AutoHealMod.config.disabledPlayers.remove(id);
        else if (!AutoHealMod.config.disabledPlayers.contains(id)) AutoHealMod.config.disabledPlayers.add(id);
        AutoHealMod.config.save();
        src.sendSuccess(() -> Component.literal("[AutoHeal] Para ti: " + (on ? "ACTIVADO" : "DESACTIVADO")), false);
        return 1;
    }

    private static int setServer(CommandSourceStack src, boolean on) {
        AutoHealMod.config.enabled = on;
        AutoHealMod.config.save();
        src.sendSuccess(() -> Component.literal("[AutoHeal] Sistema global: " + (on ? "ACTIVADO" : "DESACTIVADO")), true);
        return 1;
    }
}
