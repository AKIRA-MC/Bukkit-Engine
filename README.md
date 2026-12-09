<div align="center">

<img src=".github/assets/logo.png" alt="AKIRA" width="160" />

# AKIRA Bukkit Engine

The plugin framework every AKIRA game server ran on: commands, menus, scoreboards, nametags, client-side entities and moderation, on Spigot 1.8.8.

<a href="https://github.com/AKIRA-MC/Bukkit-Engine/commits/main"><img src="https://img.shields.io/github/commit-activity/t/AKIRA-MC/Bukkit-Engine?style=for-the-badge&label=commits&color=E8213F&labelColor=18181B" alt="Commits" /></a>
<a href="https://github.com/AKIRA-MC/Bukkit-Engine/graphs/contributors"><img src="https://img.shields.io/github/contributors/AKIRA-MC/Bukkit-Engine?style=for-the-badge&color=E8213F&labelColor=18181B" alt="Contributors" /></a>
<a href="https://github.com/AKIRA-MC/Bukkit-Engine/stargazers"><img src="https://img.shields.io/github/stars/AKIRA-MC/Bukkit-Engine?style=for-the-badge&color=E8213F&labelColor=18181B" alt="Stars" /></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-4A63FF?style=for-the-badge&labelColor=18181B" alt="MIT" /></a>
<br/>
<img src="https://img.shields.io/badge/Java_23-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 23" />
<img src="https://img.shields.io/badge/Spigot_1.8.8-F7CF0D?style=for-the-badge" alt="Spigot 1.8.8" />
<a href="https://github.com/AKIRA-MC"><img src="https://img.shields.io/badge/part_of-AKIRA-E8213F?style=for-the-badge&logo=github&logoColor=white&labelColor=18181B" alt="Part of AKIRA" /></a>

</div>

---

Part of [AKIRA](https://github.com/AKIRA-MC). Each game mode was its own plugin, and all of them sat on top of this engine so they didn't rewrite the same command parser, menu system or scoreboard for the tenth time. Player data and cross-server state come from [Shared](https://github.com/AKIRA-MC/Shared).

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
> The engine compiles against AKIRA's own artifacts (`shared-api`, `shared-client`, `akira-injector`, a patched 1.8.8 Paper) and ImanitySpigot, hosted on private Maven repositories that are offline now. To build, install them in `mavenLocal()` yourself. `shared-*` can be built from [Shared](https://github.com/AKIRA-MC/Shared).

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
