<p align="center"><img src="src/main/resources/assets/autoeasy/icon.png" width="96" alt="Auto Easy icon"></p>

<h1 align="center">Auto Easy</h1>
<p align="center"><b>by BALI</b> · Blitz Enterprises</p>

A Fabric mod for Minecraft Java **26.3** that types **easy** in chat the moment you respawn. It works when you click **Respawn** and when the server respawns you automatically.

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

Press **B** in game, or type `/autoeasy`, to open the black and gold settings screen. You can change the key under Options → Controls → Key Binds → *Auto Easy by BALI*.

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

1. Install [Fabric Loader](https://fabricmc.net/use/) for 26.3 and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Download the latest `auto-easy-*.jar` from [Releases](../../releases) and put it in your `mods` folder.

### Lunar Client

Lunar loads your own Fabric mods on 1.16.5 and newer through its Fabric add-on, and it already bundles Fabric API ([Lunar's guide](https://www.lunarclient.com/news/how-to-add-your-own-mods-to-lunar-client)):

1. In the Lunar launcher, click the version button on the left and pick **26.3**.
2. Press the button at the bottom right, then open **Mods** at the top.
3. Drag `auto-easy-*.jar` into the window and launch.

### Badlion Client

Badlion does not load outside Fabric or Forge mods and does not offer 26.x, so Auto Easy cannot run there. Badlion's own AutoGG mod is the closest built-in option.

### Forge / NeoForge

Not yet. This jar is Fabric only.

## Build

Needs Java 25.

```
./gradlew build                # jar in build/libs
./gradlew runClientGameTest    # in-game test: dies, respawns, checks chat
```

<p align="center"><img src="docs/chat.png" width="480" alt="easy sent in chat after respawning"></p>

MIT License · © 2026 BALI
