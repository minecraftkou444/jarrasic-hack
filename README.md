# Jurassic Hack

A Fabric utility client for Minecraft 1.21.11 with an ImGui menu. It has 38 modules.

Press **Tab** in game to open the menu, and Tab or Esc to close it. (Tab also shows the vanilla player list.)

## Build it yourself
1. Install JDK 21 and Gradle 9.2.1.
2. Run `gradle build` in this folder.
3. Use the jar in `build/libs/` (not the `-sources` one).

## Build with GitHub Actions
Push this folder to a GitHub repo, open **Actions**, pick the latest **build** run and download the `jurassic-hack` artifact.

## Install
Install Fabric Loader for 1.21.11 and put the jar in your `mods` folder. Fabric API is not needed.

## Add a module
Add one line in `Modules.java`, for example `add(Player, "Name", () -> { /* every tick */ });`

## Fair play
Use it in singleplayer or on servers that allow hacks. Most public servers ban them.
