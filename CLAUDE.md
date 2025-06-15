# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

This is a Gradle-based multi-module project targeting Java 23 with preview features enabled.

### Essential Commands
- `./gradlew akira` - Build and publish to local Maven repository
- `./gradlew akiraPublish` - Build and publish to remote Akira repository  
- `./gradlew shadowJar` - Create shaded JAR with dependencies
- `./gradlew build` - Standard build
- `./gradlew clean` - Clean build artifacts

### Code Quality
- GitHub Actions automatically runs checkstyle on commits
- No test framework is configured in this project

## Architecture Overview

This is a Minecraft 1.8.8 Bukkit/Spigot plugin framework with two modules:

### Module Structure
- **api/** - Public interfaces and abstract classes that plugins can use
- **engine/** - Concrete implementations of the API

### Core Architectural Patterns

1. **API/Implementation Separation**
   - All public interfaces are in the `api` module
   - Implementations are in the `engine` module
   - Access via `BukkitAPI.getInstance()` singleton

2. **Handler Pattern**
   Every major feature uses a handler class:
   - `CommandHandler` - Annotation-based command framework
   - `MenuHandler` - GUI menu system with pagination support
   - `EffectHandler` - Visual effects and fake entities
   - `ScoreboardHandler` - Scoreboard/sidebar management
   - `NametagHandler` - Custom nametags above players
   - `PlayerHandler` - Player wrapper and data management
   - `SchedulerHandler` - Task scheduling abstraction

3. **Override Pattern**
   Key systems can be customized via overrider interfaces:
   - `MenuOverrider` - Replace default menu implementations
   - `PrivateOverrider` - Custom private messaging
   - `ServerSelectorOverrider` - Custom server selector

### Key Systems

**Command Framework**
- Uses annotations: `@MainCommand`, `@SubCommand`, `@Param`
- Custom parameter types extend `PType<T>`
- Auto-generates help menus

**Menu System**  
- Base `Menu` class for all GUIs
- `Button` interface for clickable items
- Built-in pagination: `PaginatedMenu`, `BigPaginatedMenu`, etc.
- Specialized menus: `ConfirmationMenu`, `AnvilGUI`

**Fake Entity System**
- `FakeEntity` base class
- Implementations: `HologramFakeEntity`, `HumanFakeEntity`, `PictureFakeEntity`
- Client-side only, no server entities
- Supports animations and interactions

**Player System**
- `BukkitPlayer` wrapper around Bukkit's Player
- Integrates with external services (profiles, punishments, etc.)
- Extensive built-in commands and menus

### External Integrations
- **Apollo API** - Lunar Client integration
- **ViaVersion** - Multi-version support
- **Polar** - Anticheat system
- **Shared API** - Akira's ecosystem services

### Important Implementation Details
- All `Engine*` classes are the concrete implementations of API interfaces
- NMS utilities in `engine/util/nms/` for version-specific code
- Punishment system uses categories and durations
- Protocol listeners handle cross-server communication
