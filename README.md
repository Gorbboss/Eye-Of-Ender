# Eye of Ender | NeoForge 1.21.1

Unofficial port of [carnaleffigy's Eye of Ender 1.6.0](https://www.curseforge.com/minecraft/mc-mods/eye-of-ender) for the BlackForge client. MIT. This replaces the earlier independent 0.1.0 prototype.

## Install and test

Use **Java 21**, Minecraft **1.21.1** and **NeoForge 21.1.269**. Place only one Eye of Ender JAR in the client's mods directory. Remove 0.1.0 and avoid overlapping HUD or outline mods for the first test. No server installation is required.

Open the Mods menu, select Eye of Ender and choose Config. In Controls, search for Eye of Ender and assign the layout editor key (unbound by default).

1. Compare blocks, fluids, mobs and held-item actions against the Forge release.
2. Open a chest, close it and look at it again to check the cached preview.
3. Check the animated logo, chat motion, item pickups, durability, nameplates, model outlines and widget layout. Save, restart and verify persistence.
4. Test without shaders first. Repeat with Iris and your preferred shader pack. Test Curios separately if installed.

## Provenance and build

Original Forge 1.20.1 binary SHA-256: `ae668332d81f6fdb9e3adf20fda05a776a94843186c67e5b44a2516ec50583d3`. Recovered with Mojang names and IntelliJ FernFlower. The Java files retain decompiler-generated local names. The original language files, icon and animated logo are preserved. Changes include client registration, GUI layers, partial ticks, rendering APIs, item components, capabilities, maps, NeoForge settings and Iris detection.

For a development build use JDK 21 and Gradle 8.14.3, then run `gradle build`. The output is in `build/libs`. The initial test binary was built with javac and PrismLauncher's installed NeoForge libraries. Class verification and config initialization passed. In-game parity and the Gradle build remain untested.
