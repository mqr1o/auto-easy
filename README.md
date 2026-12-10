<p align="center"><img src="src/main/resources/assets/autoeasy/icon.png" width="96" alt="Auto Easy icon"></p>

<h1 align="center">Auto Easy</h1>
<p align="center"><b>by BALI</b> · Blitz Enterprises</p>

A mod for Minecraft Java **26.3 and 26.4** (Fabric; NeoForge and Forge on 26.3) that types **easy** in chat the moment you respawn. It works when you click **Respawn** and when the server respawns you automatically.

<p align="center"><img src="docs/settings.png" width="640" alt="Black and gold settings screen"></p>

## Messages

| Option | Sends |
|---|---|
| easy | `easy` |
| ez | `ez` |
| EZ | `EZ` |
| E Z | `E Z` |
| Custom | anything you type (up to 256 characters) |

Custom text that starts with `/` runs as a command instead of a chat message.

## Settings

Press **B** in game, type `/autoeasy`, or click the settings button next to Auto Easy in **Mod Menu** (Lunar Client includes Mod Menu) to open the black and gold settings screen. You can change the key under Options → Controls → Key Binds → *Auto Easy by BALI*.

Chat commands:

```
/autoeasy                 open settings
/autoeasy on | off        turn it on or off
/autoeasy mode <easy|ez|ez_caps|e_z|custom>
/autoeasy text <message>  set your own message (switches to Custom)
/autoeasy preview         show what will be sent
/autoeasy rgb on | off    rainbow chroma theme instead of gold
```

### RGB mode

Click **RGB** in the settings screen to swap gold for a moving rainbow (chroma) that flows across the screen. It runs on its own clock; it does not read Lunar Client's or Badlion's chroma settings.

<p align="center"><img src="docs/settings-rgb.png" width="480" alt="RGB mode"></p>

Settings are saved in `config/autoeasy.json`.

## How it decides you respawned

It waits for the server's death message for your player, then sends once your respawn finishes. Changing dimension (Nether portal, End portal) is not a death, so nothing is sent. A one-second cooldown stops double messages.

Servers that fake deaths without a real respawn, such as some minigames that switch you to spectator, will not trigger it.

## Install

Pick the jar for your mod loader from [Releases](../../releases) and put it in your `mods` folder:

| Loader | Jar | Also needs |
|---|---|---|
| Fabric 26.3 | `auto-easy-<version>+mc26.3.jar` | [Fabric API](https://modrinth.com/mod/fabric-api) |
| Fabric 26.4 | `auto-easy-<version>+mc26.4.jar` | [Fabric API](https://modrinth.com/mod/fabric-api) |
| NeoForge 26.3 | `auto-easy-<version>-neoforge.jar` | nothing |
| Forge 26.3 (66.1+) | `auto-easy-<version>-forge.jar` | nothing |

On NeoForge and Forge you can also open the settings from the Mods list (**Config** button).

### Lunar Client

Lunar loads your own Fabric mods on 1.16.5 and newer through its Fabric add-on, and it already bundles Fabric API ([Lunar's guide](https://www.lunarclient.com/news/how-to-add-your-own-mods-to-lunar-client)):

1. In the Lunar launcher, click the version button on the left and pick your version (26.3 or 26.4), and use the matching jar.
2. Press the button at the bottom right, then open **Mods** at the top.
3. Drag `auto-easy-*.jar` into the window and launch.

### Badlion Client

Badlion does not load outside Fabric or Forge mods and does not offer 26.x, so Auto Easy cannot run there. Badlion's own AutoGG mod is the closest built-in option.



## Build

Needs Java 25. The shared code (respawn logic, settings, screen) is in `common/`; each loader has a small entry point.

```
./gradlew build                          # Fabric 26.3 jar in build/libs
./gradlew build -Pmc=26.4                # Fabric 26.4 jar
./gradlew runClientGameTest              # Fabric in-game test: dies, respawns, checks chat
(cd neoforge && ./gradlew build)         # NeoForge jar in neoforge/build/libs
(cd forge && ./gradlew build)            # Forge jar in forge/build/libs
```

NeoForge and Forge have a test run too (`runTestClient` / `runClient -PautoEasyTest`). It loads a world named `AutoEasyTest` from their `run/saves` folder; give that world a data pack that kills the player every few seconds and check the log for `<Player> easy`.

<p align="center"><img src="docs/chat.png" width="480" alt="easy sent in chat after respawning"></p>

MIT License · © 2026 BALI
