# Rune AntiCheat

A packet based anticheat for Minecraft servers from 1.8.8 to 26.4.1. It follows every player the way their own game sees things. So far it only catches packets a real game can't send, checks for reach, fast clicking and movement are still to come.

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

## Checks

| Check | Catches | What happens |
| --- | --- | --- |
| `BadLook` | Looking further up or down than 90 degrees | Packet blocked |
| `BadPosition` | Places that aren't numbers or are far outside the world | Packet blocked, player put back |
| `BadSlot` | Picking a hotbar slot that doesn't exist | Packet blocked |
| `SelfHit` | Players hitting themselves | Hit blocked |

Staff see every one of them as an alert, at most once a second per check. Each check can be turned off in `checks.yml`.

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

`flag("details")` raises the level, sends the alert and does the setback. `block(event, "details")` does the same and stops the packet. Everything in a check runs on the player's network thread, so don't touch the Bukkit world from there.

## License

GPL 3, see `LICENSE`. Rune contains [PacketEvents](https://github.com/retrooper/packetevents), which uses the same license.
