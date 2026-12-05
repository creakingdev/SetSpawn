<p align="center">
  <img src=".github/assets/banner.png" alt="SetSpawn" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Paper-26.3-71717a?style=flat-square" alt="Paper 26.3">
  <img src="https://img.shields.io/badge/Java-25-71717a?style=flat-square" alt="Java 25">
  <img src="https://img.shields.io/badge/License-MIT-71717a?style=flat-square" alt="MIT License">
</p>

<p align="center">
  A clean, lightweight spawn plugin for Paper servers.<br>
  One spawn point, two commands, zero dependencies.
</p>

---

## Features

- **`/setspawn`** saves your exact position, including where you are looking.
- **`/spawn`** teleports you there, or another player with `/spawn <player>`.
- Sends players to spawn on first join, every join, and respawn. Each one is a toggle.
- Fully restyleable messages with [MiniMessage](https://docs.papermc.io/adventure/minimessage/format): hex colors, gradients, bold, anything.
- Spawn survives worlds that load late, such as those from multi-world plugins.
- Native Brigadier commands with tab completion and player selectors.

## Commands

| Command            | Permission              | Default   | Description                          |
|--------------------|-------------------------|-----------|--------------------------------------|
| `/spawn`           | `setspawn.spawn`        | Everyone  | Teleport to spawn.                   |
| `/spawn <player>`  | `setspawn.spawn.others` | Operators | Teleport another player to spawn.    |
| `/setspawn`        | `setspawn.admin`        | Operators | Set the spawn to your location.      |
| `/setspawn reload` | `setspawn.admin`        | Operators | Reload `config.yml` and `spawn.yml`. |

## Configuration

`plugins/SetSpawn/config.yml` is created on first start.

```yaml
teleport:
  first-join: true
  every-join: false
  respawn: true
  sound: "minecraft:entity.enderman.teleport"

messages:
  prefix: "<dark_gray><bold>»</bold></dark_gray> <gray><bold>Spawn</bold></gray> <dark_gray>|</dark_gray> "
  spawn-set: "<prefix><gray>Spawn set at <white><bold><x>, <y>, <z></bold></white> in <white><bold><world></bold></white>."
  teleported: "<prefix><gray>Teleported to <white><bold>spawn</bold></white>."
  # ...
```

Set any message to `""` to turn it off. Run `/setspawn reload` to apply changes without a restart.

## Building

Requires Java 25.

```sh
./gradlew build
```

The jar is written to `build/libs/`.

## License

[MIT](LICENSE)
