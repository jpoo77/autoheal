package com.autoheal;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

public class AutoHealMod implements ModInitializer {
    public static final String MOD_ID = "autoheal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static AutoHealConfig config;
    private int tickCounter = 0;

    @Override
    public void onInitialize() {
        config = AutoHealConfig.load();
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> AutoHealCommand.register(dispatcher));
        LOGGER.info("[AutoHeal] Cargado: curación cada {} s", config.intervalSeconds);
    }

    private void onServerTick(MinecraftServer server) {
        if (!config.enabled) return;
        tickCounter++;
        if (tickCounter < config.intervalSeconds * 20) return;
        tickCounter = 0;

        for (ServerPlayer player : new ArrayList<>(server.getPlayerList().getPlayers())) {
            if (config.disabledPlayers.contains(player.getUUID().toString())) continue;
            try {
                healParty(server, player);
            } catch (Throwable t) {
                LOGGER.error("[AutoHeal] Error curando a {}", player.getGameProfile().getName(), t);
            }
        }
    }

    /**
     * Ejecuta el comando oficial de Cobblemon (/healpokemon) como el propio jugador.
     * Cura solo el equipo de ese jugador y Cobblemon se encarga de no curar durante un combate.
     */
    private void healParty(MinecraftServer server, ServerPlayer player) {
        CommandSourceStack source = player.createCommandSourceStack()
                .withPermission(4)
                .withSuppressedOutput();
        server.getCommands().performPrefixedCommand(source, config.healCommand);
    }
}
