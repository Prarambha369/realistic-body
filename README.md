# Realistic Body

An original Fabric Minecraft mod with per-player fat, muscle, part health, healing items, a body HUD, and server-side admin commands.

## Run

```sh
./gradlew runClient
```

Use `B` to toggle the body HUD. Configuration is read from `config/realisticbody.properties`; set `changeSpeed` to crank up body changes.

Operator command:

```text
/body
/body help
/body get
/body set fat 50
/body set muscle 25
```

The bare command and `/body help` print usage. Set commands confirm the updated value.
