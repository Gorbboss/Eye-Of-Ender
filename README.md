# Eye of Ender • BlackForge

Unofficial, independently written client HUD inspired by [Eye of Ender by carnaleffigy](https://www.curseforge.com/minecraft/mc-mods/eye-of-ender). No original code or assets are bundled. This is a first playable build, without guaranteed feature parity.

## Install

Use Java 21, Minecraft 1.21.1 and NeoForge 21.1.269. Add **eye_of_ender-0.1.0-neoforge-1.21.1.jar** to the client mods folder. Remove any other eye_of_ender JAR. Avoid overlapping HUDs like Jade. No extra mod dependencies or server install.

## Test in a disposable world

1. Look at stone, then a water source with an empty bucket. Check the name, icon and use-key hint.
2. Look at a villager and an injured mob. Check the trade hint and health bar.
3. Open and close an oak door. Check that its hint changes. Pan the camera to see the panel tilt.
4. Fill a single chest with nine stacks. Look at it after closing it. Expect eight stacks and an overflow count when the display has enough space.
5. Hide the HUD with F1. Open a menu or look into the sky. The overlay should disappear.

After first launch, edit `config/eye_of_ender.properties` and restart. Toggle enabled, tilt, fluids, contents, actions, modName or health. Adjust top (GUI pixels) and scale (0.5–2).

## Limits

Hints cover common vanilla actions and do not simulate interactions. The inventory preview samples loaded vanilla containers four times per second on the integrated server, skipping locked or ungenerated loot. A double chest shows only the targeted half. No remote multiplayer inventory queries. Labels for actions are English. This build has no in-game config screen.

## Build

Use JDK 21 and Gradle 8.14.3. Run `gradle build` in the project root. The output goes to `build/libs`. The initial binary was compiled directly against PrismLauncher's NeoForge 21.1.269 client libraries.
