# Rune AntiCheat

Rune is a packet based anticheat for Minecraft servers from version 1.8.8 to 26.4.1. It detects players who use modified game clients to gain an unfair advantage, stops the actions that the normal game would not allow, and informs the server's staff.

## Purpose

A Minecraft server trusts much of what a player's game tells it. Modified clients take advantage of that trust. Rune examines the information each player sends and compares it with what the unmodified game is able to do.

Rune is built around three goals:

- **Accuracy.** Legitimate players should not be affected, including those with a slow or unstable connection.
- **Control.** Rune reports and blocks. Whether a player is punished is the decision of the server's owner.
- **Compatibility.** One file covers every supported server version, without any other plugin being required.

## How it works

Rune reads the network traffic between each player and the server. From it, Rune keeps a separate picture of the game for every player: their position, their surroundings, the other players they can see and the state of their character.

Because of network delay, a player always sees the world slightly later than the server does. Rune measures this delay continuously and judges every action by what the player's own game was showing at that moment, not by the current state of the server. This is what allows it to treat players with a high ping fairly.

When an action is not possible in the unmodified game, Rune can:

1. Block the action, or return the player to their last valid position
2. Send an alert to staff members and the console
3. Raise the player's violation level, which returns to zero after a period without violations
4. Run a command, such as a kick, once a chosen level is reached. This is turned off by default

Rune never bans a player on its own.

## Requirements

| | |
| --- | --- |
| **Server software** | Paper, Spigot, Purpur or Folia |
| **Server version** | 1.8.8 to 26.4.1 |
| **Java** | Java 8 or newer, as required by the server version |
| **Operating system** | Linux, Windows or macOS |

- **Proxies:** On a network with Velocity, BungeeCord or Waterfall, install Rune on the servers behind the proxy and not on the proxy itself.
- **Other client versions:** ViaVersion, ViaBackwards and ViaRewind are supported and entirely optional. They are only needed to let players join with a different game version than the server's. Install them on the server, not on the proxy.
- **Bedrock Edition:** Players who join through Geyser are recognised and are not checked.

Forge, Fabric and NeoForge servers are not supported.

## Installation

1. Download `Rune-<version>.jar` from the [latest release](https://github.com/x7/rune/releases/latest).
2. Place the file in the server's `plugins` folder.
3. Restart the server.

The default settings are suitable for most servers.

## Configuration

Rune creates its files in `plugins/Rune`. Changes take effect after `/rune reload`.

| File | Contents |
| --- | --- |
| `config.yml` | Alerts, violation levels, permissions and punishments |
| `checks.yml` | Every check, with options to turn it off or to exclude it from punishments |
| `messages.yml` | All texts, with support for `&` colours, hex colours and MiniMessage |

It is recommended to observe the alerts on your own server for some time before turning punishments on.

## Commands and permissions

| Command | Permission | Description |
| --- | --- | --- |
| `/rune alerts` | `rune.alerts` | Turns your own alerts on or off |
| `/rune info <player>` | `rune.info` | Shows a player's game version, client, ping and violation levels |
| `/rune reload` | `rune.reload` | Reloads all configuration files |

All commands also require `rune.command`. Operators have these permissions by default. Players with `rune.bypass` are never flagged, and nobody has that permission by default.

## For developers

Other plugins can read a player's data through `RuneApi.get()` and react to two events, both of which can be cancelled:

| Event | Called when |
| --- | --- |
| `RuneFlagEvent` | a check has flagged a player |
| `RunePunishEvent` | a punishment command is about to run |

Both events can be called outside the main server thread.

### Building

Building requires JDK 21 and Maven:

```
mvn package
```

The finished file is `plugin/target/Rune-<version>.jar`.

### Writing a check

Extend `Check`, override the methods you need and register the class once with `Rune.register`. Its options are added to `checks.yml` automatically.

| Method | Called when |
| --- | --- |
| `onMove` | the player has moved. `move.kind` separates teleports and repeated packets from normal movement |
| `onAttack` | the player has attacked an entity |
| `onTick` | the player's game has completed a tick |
| `onReceive`, `onSend` | any packet is received or sent |

`flag("details")` raises the violation level and sends the alert. `block(event, "details")` does the same and also stops the packet. Checks run on the player's network thread and must not access the Bukkit world from there.

## License

Rune is licensed under the GNU General Public License, version 3. See `LICENSE` for the full text. It includes [PacketEvents](https://github.com/retrooper/packetevents), which is published under the same license.
