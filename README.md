![Realistic Body banner](branding/banner.png)

# Realistic Body

Survive with a body that responds to nutrition, activity, and injury.

## Features

- Per-player fat, muscle, and health for six body parts.
- Injuries affect the player's appearance and can cause effects when severe.
- A body HUD, toggleable with **B**, displays body-part health, fat, and muscle.
- Craftable bandages and leg splints restore injured body parts.
- Operator commands for inspecting and adjusting body stats.

## How to use

Press **B** to toggle the HUD. A bandage heals the most injured part by 25 health; a splint heals injured legs by 35 health each.

Crafting recipes:

| Item | Recipe |
| --- | --- |
| Bandage | 1 paper + 1 string, shapeless |
| Leg splint | 4 sticks arranged in a 2x2 square |

Operator commands (body-part health is 0–100; fat and muscle are -100–100):

```text
/body
/body help
/body get
/body set fat 50
/body set muscle 25
/body set left_leg 80
```

The bare command and `/body help` print usage. Set commands confirm the updated value.

## Install

Use Minecraft **26.4**, **Fabric Loader 0.20.1 or newer**, **Fabric API for Minecraft 26.4**, and **Java 25 or newer**. Put the Realistic Body jar and Fabric API jar in the Minecraft `mods` directory.

## Build from source

With Java 27 installed, run:

```sh
./gradlew build
```

## License

ARR (All Rights Reserved).
