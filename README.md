<img src="src/main/resources/assets/glide-gauge/icon.png" width="96" align="right" alt="">

# Glide Gauge

A small instrument panel for elytra flights: speed, height, rockets and how long your wings will last.

![Screenshot](docs/screenshot.png)

## What it does

- Shows up when you glide and goes away when you land.
- Speed, height above the ground and an arrow for climbing or sinking.
- Flight time left on your elytra, with Unbreaking taken into account.
- Rockets you still carry, in the inventory and in your off hand.
- Turns red and warns you before you hit the ground too fast, and when your wings have less than a minute left.

## Settings

`config/glide-gauge/settings.json`: `warnGround` and `warnWings` (`true`) switch the two warnings.

## Good to know

- Client side only, works on any server.
- Unbreaking works by chance, so the flight time is an average.
- Height is measured to the block below you, or to the bottom of the world when there is none.
- English and Turkish.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the jar from [Releases](https://github.com/wKerem-tech/glide-gauge/releases) in your `mods` folder.

## Build

`./gradlew build` needs Java 25 for Gradle and Java 21 for the mod, and puts the jar in `build/libs`. `./gradlew runClientGameTest` starts the real game and plays through the mod; the same test runs on every push.

## License

[MIT](LICENSE). The code was written with [Claude Code](https://claude.com/claude-code).
