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
2. Download `auto-easy-1.0.0.jar` from [Releases](../../releases) and put it in your `mods` folder.

Lunar Client and Badlion Client have not been tested. The mod only needs Fabric and Fabric API, so it can load in any launcher that runs Fabric mods on 26.3.

## Build

Needs Java 25.

```
./gradlew build                # jar in build/libs
./gradlew runClientGameTest    # in-game test: dies, respawns, checks chat
```

<p align="center"><img src="docs/chat.png" width="480" alt="easy sent in chat after respawning"></p>

MIT License · © 2026 BALI
