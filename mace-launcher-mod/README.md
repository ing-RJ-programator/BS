# Mace Boost

Fabric mod for Minecraft Java Edition 26.2.

- Every player gets a mace when joining or respawning. A missing mace is restored automatically.
- Maces cannot be thrown away, including on death.
- Killing a living entity grants a randomly selected registered enchantment at a random valid level to the player's mace. This includes enchantments that normally do not apply to a mace, such as Protection.
- Right-clicking with a mace launches the player upward by about five blocks.

## Requirements

- Java 25
- Minecraft 26.2
- Fabric Loader and Fabric API for 26.2

## Build

From this directory, run:

```powershell
.\gradlew.bat build
```

Copy `build\libs\maceboost-1.0.0.jar` into the Minecraft `mods` folder. Install Fabric API in the same profile.
