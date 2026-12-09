<div align="center">

<img src=".github/assets/logo.png" alt="AKIRA" width="160" />

# AKIRA Bukkit Engine

The plugin framework every AKIRA game server runs on: commands, menus, scoreboards, nametags, client-side entities and staff tools, on Spigot 1.8.8.

[![Build](https://img.shields.io/github/actions/workflow/status/AKIRA-MC/Bukkit-Engine/actions.yml?branch=main&style=flat-square&label=build)](https://github.com/AKIRA-MC/Bukkit-Engine/actions)
[![Commits](https://img.shields.io/github/commit-activity/t/AKIRA-MC/Bukkit-Engine?style=flat-square&label=commits)](https://github.com/AKIRA-MC/Bukkit-Engine/commits/main)
[![Last commit](https://img.shields.io/github/last-commit/AKIRA-MC/Bukkit-Engine?style=flat-square)](https://github.com/AKIRA-MC/Bukkit-Engine/commits/main)
[![Contributors](https://img.shields.io/github/contributors/AKIRA-MC/Bukkit-Engine?style=flat-square)](https://github.com/AKIRA-MC/Bukkit-Engine/graphs/contributors)
[![Java](https://img.shields.io/badge/java-23-orange?style=flat-square)](https://openjdk.org/projects/jdk/23/)
[![Minecraft](https://img.shields.io/badge/minecraft-1.8.8-brightgreen?style=flat-square)](#)
[![License](https://img.shields.io/github/license/AKIRA-MC/Bukkit-Engine?style=flat-square)](LICENSE)

</div>

---

AKIRA is a French Minecraft network (UHC, Practice, Lobby…). Each game mode is its own plugin, and all of them sit on top of this engine so they don't rewrite the same command parser, menu system or scoreboard for the tenth time. Player data and cross-server state come from [Shared](https://github.com/AKIRA-MC/Shared).

It's published as is: real production code, written since 2023 by a small team, not a polished framework.

## Modules

| Module | What it is |
| --- | --- |
| `api` | Interfaces, annotations and base classes. What a game plugin compiles against. |
| `engine` | The implementation, plus the network-wide features (moderation, 2FA, Tebex, anticheat hooks, ViaVersion and Lunar Client support). |

## What's inside

- **Commands**: annotation-based, with typed parameters, tab completion and generated help.
- **Menus**: inventory GUIs with pagination, confirmation dialogs and anvil input.
- **Client-side entities**: holograms, NPCs and pixel-art pictures that only exist in packets.
- **Scoreboards, nametags, tab list, boss bars**: flicker-free and per player.
- **Moderation**: sanctions, freeze and reports, wired to Shared.
- **Cosmetics**: animated cosmetics with keyframed positions.
- **Overriders**: a game plugin can replace the default menus, private messaging or server selector without forking the engine.

## Usage

Everything goes through the static `BukkitAPI` facade.

```java
@MainCommand(names = {"ac", "anticheat"}, weight = RankWeight.MOD, helpCommand = "help")
public class AntiCheatCommand {

    @SubCommand(names = "cps", description = "Show a player's CPS", async = true)
    public void cps(Player sender, @Param(name = "player") Player target) {
        // ...
    }
}

BukkitAPI.getCommandHandler().registerCommandWithSubCommands(new AntiCheatCommand());
```

## Building

Requires JDK 23 (preview features enabled).

```sh
./gradlew build
```

Shaded jars land in `api/build/libs` and `engine/build/libs`.

> [!NOTE]
> The engine compiles against AKIRA's own artifacts (`shared-api`, `shared-client`, `akira-injector`, a patched 1.8.8 Paper) and ImanitySpigot, hosted on private Maven repositories. Without credentials, you'll need to install them in `mavenLocal()` yourself. `shared-*` can be built from [Shared](https://github.com/AKIRA-MC/Shared).

## Related

- [Shared](https://github.com/AKIRA-MC/Shared): profiles, ranks, punishments and cross-server messaging.
- [Velocity Engine](https://github.com/AKIRA-MC/Velocity-Engine): the proxy side.

## Contributors

<a href="https://github.com/AKIRA-MC/Bukkit-Engine/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=AKIRA-MC/Bukkit-Engine" alt="Contributors" />
</a>

## Star history

<a href="https://star-history.com/#AKIRA-MC/Bukkit-Engine&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=AKIRA-MC/Bukkit-Engine&type=Date&theme=dark" />
    <img src="https://api.star-history.com/svg?repos=AKIRA-MC/Bukkit-Engine&type=Date" alt="Star history" width="600" />
  </picture>
</a>

## License

[MIT](LICENSE).
