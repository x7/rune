# Rune AntiCheat

A packet based anticheat for Minecraft servers from 1.8.8 to 26.4.1. This is the base: it follows every player the way their own game sees things, but it has no checks yet, so it doesn't catch anyone.

## Supported

- **Servers:** Paper, Spigot, Purpur and Folia.
- **Proxies:** Rune goes on the servers behind the proxy, not on the proxy itself.
- **Other client versions:** install ViaVersion, ViaBackwards and ViaRewind on the server itself, not on the proxy.
- **Bedrock players** who join through Geyser are recognised and left alone.

Mod servers (Forge, Fabric, NeoForge) and servers older than 1.8.8 are not supported.

## Setup

Put the jar into `plugins` and start the server. After a change in the config type `/rune reload`.

| Command | Permission | What it does |
| --- | --- | --- |
| `/rune alerts` | `rune.alerts` | Turns alerts on or off for you |
| `/rune info <player>` | `rune.info` | Version, client, ping and levels of a player |
| `/rune reload` | `rune.reload` | Loads the files again |

Players with `rune.bypass` are never flagged. Punishments are off until you turn them on.

## Building

`mvn package` with JDK 21. The jar is `plugin/target/Rune-<version>.jar`.

## Adding a check

Extend `Check`, override what you need and register it once with `Rune.register`. Its options show up in `checks.yml` on their own.

| Method | Called when |
| --- | --- |
| `onMove` | the player moved, `move.kind` tells teleports and repeated packets apart |
| `onAttack` | the player hit an entity |
| `onTick` | the player's game finished a tick |
| `onReceive`, `onSend` | any packet comes in or goes out |

`flag("details")` raises the level, sends the alert and does the setback. Everything in a check runs on the player's network thread, so don't touch the Bukkit world from there.

## License

GPL 3, see `LICENSE`. Rune contains [PacketEvents](https://github.com/retrooper/packetevents), which uses the same license.
