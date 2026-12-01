# ItemFrameController

A Paper, Spigot, and Bukkit plugin for Minecraft 1.16 - 26.3 that controls item frame interactions in selected worlds. It protects item frames and glow item frames from rotation, item placement/removal, player/entity damage, explosions, physics updates, and placement in restricted worlds.

[![License](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)
[![Version](https://img.shields.io/badge/version-1.1.0-green)]()
[![Platform](https://img.shields.io/badge/platform-Paper%20%7C%20Spigot%20%7C%20Bukkit-lightgrey)]()
[![Minecraft](https://img.shields.io/badge/Minecraft-1.16--26.3-green)]()

## What is it

ItemFrameController gives server administrators fine-grained control over item frames (including Glow Item Frames) in specific worlds. It is ideal for protecting museum builds, adventure maps, custom hubs, or any area where item frames must stay intact.

The plugin works only in worlds listed in `restricted-worlds`. Players in Creative mode or with the `itemframecontroller.bypass` permission bypass all restrictions so builders and staff can work normally.

## Features

- Blocks item frame rotation when a player right-clicks a frame containing an item.
- Blocks placing items into empty item frames.
- Blocks taking/knocking items out of item frames.
- Blocks players and projectiles shot by players from breaking item frames.
- Blocks non-player entities, explosions, and block physics from destroying item frames.
- Blocks placing new item frames in restricted worlds.
- Supports standard `&` color codes via Bukkit's built-in `ChatColor` API.
- Includes `/itemframecontroller` (`/ifc`) command with full tab completion to reload config and manage restricted worlds in-game.
- Respects cancelled events from other protection plugins (e.g., WorldGuard).
- Zero external dependencies.

## Installation

1. Download the ItemFrameController `1.1.0` JAR.
2. Place the JAR in your server's `plugins` folder.
3. Restart the server or load the plugin with a plugin manager.
4. Edit `plugins/ItemFrameController/config.yml` or use `/ifc` commands to configure restricted worlds.

## Commands & Permissions

### Commands
Alias: `/ifc`

| Command                    | Description                                               | Permission                  |
|:---------------------------|:----------------------------------------------------------|:----------------------------|
| `/ifc reload`              | Reloads `config.yml` from disk                            | `itemframecontroller.admin` |
| `/ifc list`                | Displays all currently protected worlds                   | `itemframecontroller.admin` |
| `/ifc addworld <world>`    | Adds a world to `restricted-worlds` and saves config      | `itemframecontroller.admin` |
| `/ifc removeworld <world>` | Removes a world from `restricted-worlds` and saves config | `itemframecontroller.admin` |

### Permissions

| Permission                   | Description                                                      | Default |
|:-----------------------------|:-----------------------------------------------------------------|:--------|
| `itemframecontroller.admin`  | Grants access to `/itemframecontroller` (`/ifc`) commands        | `op`    |
| `itemframecontroller.bypass` | Allows bypassing all item frame restrictions in protected worlds | `op`    |

## Configuration

The default `config.yml`:

```yaml
restricted-worlds:
  - world
  - custom_world

prevent-rotation: true
prevent-placing-items: true
prevent-taking-items: true
prevent-knocking-by-player: true
prevent-knocking-by-entity: true
prevent-placing-frames: true
prevent-explosion-break: true
prevent-physics-break: true

messages:
  rotation: "&cYou cannot rotate item frames in this world!"
  placing-items: "&cYou cannot place items into item frames here!"
  taking-items: "&cYou cannot take items from item frames here!"
  knocking-by-player: "&cYou cannot break item frames here!"
  knocking-by-entity: "&cEntities cannot destroy item frames here!"
  placing-frames: "&cYou cannot place item frames in this world!"

```

* `restricted-worlds`: Case-sensitive list of world names where restrictions apply.
* `messages`: Supports `&` color codes (e.g. `&c`, `&6`, `&l`). Set any message to `""` to disable chat output while still cancelling the action.

## Compatibility

* **Minecraft:** 1.16 - 26.3
* **Platform:** Paper, Spigot, Bukkit
* **Java:** 8 or higher
* **Dependencies:** None

## License

This project is distributed under the [GNU General Public License v3.0](LICENSE).