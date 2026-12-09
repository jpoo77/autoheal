# AutoHeal (Cobbleverse / Cobblemon 1.7.3 · Minecraft 1.21.1 · Fabric)

Cada cierto tiempo cura automáticamente tu equipo (HP, estado y PP) ejecutando el comando oficial
`/healpokemon` de Cobblemon como cada jugador. Cobblemon no cura durante un combate.
No usa clases de Cobblemon, solo ese comando.

## Config (`config/autoheal.json`, se crea al primer arranque)
- `intervalSeconds`: cada cuántos segundos se cura (60 por defecto).
- `healCommand`: comando de Cobblemon que se ejecuta (sin barra). Por defecto `healpokemon`.
- `enabled`: interruptor global. `disabledPlayers`: jugadores que lo apagaron para sí.

## Comandos
- `/autoheal [status]` · `/autoheal on` · `/autoheal off` (cada jugador, para sí mismo)
- `/autoheal server on|off` y `/autoheal reload` (solo ops / permiso 2)

## Compilar
Subí todo a un repositorio de GitHub (la carpeta `.github` incluida) y bajá el jar desde Actions → Artifacts.
O en tu PC con JDK 21 y Gradle 8.10+: `gradle build` → `build/libs/autoheal-1.0.0.jar`.
