package com.autoheal;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Configuración guardada en config/autoheal.json */
public class AutoHealConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autoheal.json");

    /** Interruptor global (solo ops: /autoheal server on|off). */
    public boolean enabled = true;
    /** Cada cuántos segundos se cura el equipo. */
    public int intervalSeconds = 60;
    /** Comando de Cobblemon que se ejecuta como cada jugador (sin la barra inicial). */
    public String healCommand = "healpokemon";
    /** UUID de jugadores que lo desactivaron para sí mismos (/autoheal off). */
    public List<String> disabledPlayers = new ArrayList<>();

    public static AutoHealConfig load() {
        AutoHealConfig cfg = null;
        try {
            if (Files.exists(FILE)) {
                cfg = GSON.fromJson(Files.readString(FILE), AutoHealConfig.class);
            }
        } catch (Exception e) {
            AutoHealMod.LOGGER.error("[AutoHeal] No se pudo leer la config, uso valores por defecto", e);
        }
        if (cfg == null) cfg = new AutoHealConfig();
        if (cfg.disabledPlayers == null) cfg.disabledPlayers = new ArrayList<>();
        if (cfg.intervalSeconds < 1) cfg.intervalSeconds = 1;
        if (cfg.healCommand == null || cfg.healCommand.isBlank()) cfg.healCommand = "healpokemon";
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            AutoHealMod.LOGGER.error("[AutoHeal] No se pudo guardar la config", e);
        }
    }
}
