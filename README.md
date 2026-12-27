# Simply Legacy for Minecraft 26.3

A fork of the [Simply Legacy](https://modrinth.com/modpack/simply-legacy) modpack for Minecraft 26.3 (Fabric).
It starts from the pack's 26.3 "Fly" edition and brings back what only the 26.1.2 edition had.

## Changes from the 26.3 "Fly" edition

- **Title screen:** the pack config now enables the global resource packs by their real file names (`.zip`), so the console title screen loads.
- **Armor overlay:** the armored player figure no longer pops up when you change armor or close an inventory while wearing armor. It still shows while you sprint, sneak, swim or fly.
  To turn it off completely, disable the animated character in the Legacy4J options.
- **Play Game menu:** fixed a crash between Legacy4J and BisectHosting's menu mod that kept the menu from opening.
- **Mods ported from 26.1.2** (source in `mods/`): L4J Addons, Stfu, Console Advancement Sounds, Clarity, No Prying Eyes, Legacy World Sizes.
- **Legacy Nether: Extended** converted to the 26.3 data pack format.
- **Added back, 26.3 releases or compatible builds:** Bobby, Cubes Without Borders, Fabrishot, BisectHosting menu, Immersive Optimization, Particle Core.

## Install on a Steam Deck

1. Switch to Desktop Mode (Steam button > Power > Switch to Desktop).
2. Download [Install-Simply-Legacy.desktop](https://github.com/nicoladen05/simply-legacy/releases/latest/download/Install-Simply-Legacy.desktop) and double-click it, or run this in Konsole:

   ```sh
   curl -fLO https://github.com/nicoladen05/simply-legacy/releases/latest/download/simply-legacy-steamdeck.pyz && python3 simply-legacy-steamdeck.pyz
   ```
3. Sign in with your Microsoft account when Prism Launcher opens, then close it.
4. Go back to Gaming Mode. Simply Legacy is in your library under Non-Steam. If the controls don't respond, choose the "Gamepad" layout in its controller settings.

The installer sets up Prism Launcher, the Steam Deck Edition title and button hints, and a frame rate limit that fits your model (90 on OLED, 60 on LCD).
Run it again to update: worlds and changed settings are kept.
To install a pack you built yourself, add `--pack build/Simply-Legacy-<version>.mrpack`.

## Known gaps

- **Mini games are missing.** They come from Minimega, which is closed source and has no 26.3 release, so it can't be ported or included here.
- L4J Addons no longer has its touchscreen option, because Minecraft 26.3 removed that setting.

## Build

You need Python 3 and JDK 25. If JDK 25 isn't your default Java, point `JAVA_HOME` at it.

```sh
python3 tools/build.py              # everything: build/Simply-Legacy-<version>.mrpack
python3 tools/build.py stfu         # only the named mods: build/mods/*.jar
```

Import the `.mrpack` in the Modrinth App, Prism Launcher or another launcher that supports it.

## Legacy4J on a server with Carpet

Legacy4J loads a Minecraft class too early, so a server that also runs [Carpet](https://github.com/gnembon/fabric-carpet) crashes at startup.
This builds a patched copy in `build/server/`. Put it in the server's `mods` folder instead of the normal Legacy4J jar:

```sh
python3 tools/build.py --server-legacy4j
```

- Players without Legacy4J can't join a server that runs it, patched or not.
- Don't share the patched jar: Legacy4J is "All Rights Reserved".

## Layout

- `pack/`: the Modrinth pack index, configs and resource packs
- `mods/`: source of the mods that are built here
- `tools/`: the build script and the Steam Deck installer

To publish a release, run the Release workflow on GitHub or push a `v*` tag.

## Credits and licenses

The pack is by the Simply Legacy authors and is licensed under [GPL-3.0-or-later](LICENSE). The mods in `mods/` keep their own licenses:

| Mod | Authors | License |
| --- | --- | --- |
| [L4J Addons](https://modrinth.com/mod/Y6ctjnsD) | creepereater201 | MIT |
| [Stfu](https://github.com/ItsFelix5/stfu) | ItsFelix5 | MIT |
| [Console Advancement Sounds](https://github.com/Nostalgica-Reverie/Console-Advancement-Sounds) | Jab125, NicSonic -_- | LGPL-2.1-only |
| [Clarity Mod](https://modrinth.com/mod/GnCu0CQT) | creepereater | MIT |
| [No Prying Eyes](https://github.com/Daxanius/NoPryingEyes) | Daxanius, TechPro424 | MIT |
| [Legacy World Sizes](https://github.com/Wilyicaro/Legacy-World-Sizes) | Wilyicaro | MIT |
| [Legacy Nether: Extended](https://modrinth.com/datapack/legacy-nether-extended) | Pigzone00 | CC-BY-SA-4.0 |
| Simply Legacy Compat | this fork | GPL-3.0-or-later |

All of them were changed to run on Minecraft 26.3.
