![Realistic Body banner](branding/banner.png)

[![Modrinth](https://img.shields.io/modrinth/dt/realistic-body?logo=modrinth&label=Modrinth)](https://modrinth.com/mod/realistic-body)

Download on Modrinth: https://modrinth.com/mod/realistic-body

# Realistic Body

Survive with a body that responds to nutrition, activity, and injury.

## Features

- Per-player fat, muscle, and health for six body parts.
- Injuries affect the player's appearance and can cause effects when severe.
- A compact body HUD, toggleable with **H**, displays one labeled, colored bar per stat.
- Craftable bandages and leg splints restore injured body parts.
- Operator commands for inspecting and adjusting body stats.

## How to use

![How to use Realistic Body](branding/how-to-use.png)

Press **H** to toggle the HUD. It appears at the top-left, stays out of the chat area, and is hidden while chat or the F1 interface hide is open. Set `hudEnabled=false` in `config/realisticbody.properties` to start with the HUD disabled.

Eating increases fat, while sprinting, swimming, mining, and successful combat train muscle. A sustained lack of food burns fat first and then muscle. Falls injure both legs; other hits affect the part nearest their impact point. Severe leg injuries slow movement, while arm injuries reduce mining and attack speed; damaged limbs darken visibly. Body shape scales smoothly with stats: maximum fat doubles torso width and depth, adds a belly, and thickens limbs; maximum muscle broadens the chest and shoulders into a V-shaped build and gives the arms and legs more bulk. Armor and held items follow the body proportions, the head stays its normal size, and the gameplay hitbox remains unchanged.

A bandage heals the most injured part by 25 health; a splint heals each injured leg by 35 health. Body state is saved per player across relogs and retained after death.

![Front and side comparison of normal, maximum fat, maximum muscle, and combined body shapes](branding/screenshots/body-shape-comparison.png)

The comparison image and its individual framebuffer captures are in `branding/screenshots/`: `body-shape-{normal,fat,muscle,fat-muscle}-{front,side}.png`. The combined-state front capture also shows an injured leg in `realistic-body-fat-muscle-injury.png`.

The bandage and splint item icons are shown together in `branding/screenshots/items-hotbar.png`.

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

Run the Fabric server GameTests with `./gradlew runBodyGameTestServer`. Run the framebuffer client GameTest with `./gradlew runBodyClientGameTest`; it writes the front/side captures, the item hotbar screenshot, and `branding/screenshots/realistic-body-fat-muscle-injury.png`. It also renders players in armor and saves those captures in `run/gametest-client/screenshots/`.

## More mods by me

- **[Chikem Mod](https://modrinth.com/mod/chikem-mod)**: ride chickens with special powers. [Source](https://github.com/Prarambha369/chikemMod)
- **[Fuse Items](https://modrinth.com/mod/fuse-items)**: fuse any two items into one that keeps both abilities. [Source](https://github.com/Prarambha369/fuse-items)

## License

MIT. See [LICENSE](LICENSE).
