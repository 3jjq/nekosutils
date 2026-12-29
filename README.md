<div align="center">

<img src="src/main/resources/assets/nekosutils/icon.png" width="128" alt="Nekos Utils icon">

# Nekos Utils

**PvP and survival utilities in one mod that looks like vanilla Minecraft.**
Armor HUD, totem pops, shield colors, hit range, zoom, shulker previews and more.

Fabric · Minecraft **1.21.11** and **26.2** · client-side

[**Download the latest version**](../../releases/latest)

made by **neko aka 3jjq**

</div>

![The HUD in a fight](docs/hud.jpg)

- **Vanilla look:** the HUD is drawn with the game's own hotbar texture, and the menus use vanilla buttons.
- **Your choice:** every feature can be turned off or adjusted.
- **No preset keys:** every keybind starts empty, so nothing clashes with your controls.

## Features

### HUD
- **Armor HUD** in hotbar slots, with a low durability warning and optional numbers in the color of the durability bar
- **Totem count**, and a **potion count** for each type
- **Item counter** for any items you choose
- **Cooldown timers** for pearls, wind charges, shields and more
- **Tool durability** for the item in your hand
- **FPS, ping, clock** and a **sprint and sneak** indicator

### PvP
- **Totem pop counter** next to player names, which resets on death
- **Shield colors** while a shield is being raised, and while yours is disabled
- **Hit range circles** around you and other players you can see
- **Crosshair color** when a target is in reach
- **Low health warning**
- **Scroll wheel lock**, so you never leave your hotbar slot by accident

![Hit range circles and custom hitboxes](docs/hit-range.jpg)

![Shield while it is being raised, and while it is disabled](docs/shield.jpg)

### Visuals
- **Low fire**, **low shield** and a **smaller totem animation**
- **Hurt camera** strength, and an option to stop the hearts from blinking
- **Custom hit color**
- **Custom hitboxes** (F3 + B) with your own colors and line width

### Survival
- **Shulker preview** when you point at a shulker box
- **Effect timers and levels** on the vanilla icons
- **Saturation** on the hunger bar, and a preview of what your food will fill
- **Coordinates** with direction, biome and Nether conversion
- **Death location** in chat, which only you can see
- **Break warning** before your tool is gone
- **Zoom** with scroll wheel control, and **fullbright**

![Shulker preview](docs/shulker.jpg)

![Without and with zoom](docs/zoom.jpg)

![Night without and with fullbright](docs/fullbright.jpg)

### Chat
- **Highlighter** for your name and any words you choose
- **Longer chat history**, up to 10,000 lines
- **Timestamps**

## Settings

Open them from **Options > Nekos Utils...** or with [Mod Menu](https://modrinth.com/mod/modmenu). There is a search box, a tooltip for each setting and a reset button next to it.

![Settings](docs/settings.jpg)

**Edit HUD Layout** lets you add, remove and move everything on your HUD:

| Input | Action |
| --- | --- |
| Drag | Move a part, with snapping to edges and other parts |
| Shift while dragging | Move without snapping |
| Scroll | Change the size |
| **x** on a part, or right click | Remove it |
| **Add...** | Put removed parts back where they were |
| Arrow keys | Move by one pixel |

![Removing a part with the x](docs/editor.jpg)

![Adding parts back](docs/editor-add.jpg)

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for your Minecraft version: 0.17.3 or newer for 1.21.11, 0.18.4 or newer for 26.2.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for the same version.
3. Download the matching jar from the [latest release](../../releases/latest):

   | Minecraft | File | Java |
   | --- | --- | --- |
   | 1.21.11 | `nekosutils-1.1.0+1.21.11.jar` | 21+ |
   | 26.2 | `nekosutils-1.1.0+26.2.jar` | 25+ |

4. Put both jars into your `mods` folder and start the game.

To use zoom, pick a key first under **Options > Nekos Utils... > Keybinds**.

## Good to know

- **Server rules:** hit range circles, the crosshair color and fullbright are off by default, because some servers do not allow them. Check the rules before you turn them on.
- **No cheats:** there is no auto totem, auto clicker, macro or player radar.
- **Other players' shields:** they only show the raising color. The game does not tell you when someone else's shield is disabled.

Found a bug or have an idea? [Open an issue](../../issues).

## Build it yourself

You need JDK 25.

```
./gradlew build
```

The jars end up in `versions/<minecraft version>/build/libs`. `./gradlew :26.2:runClientGameTest` plays through the features in a hidden, silent game and saves screenshots.

---

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
