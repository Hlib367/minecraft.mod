# How to run mod_minecraft on a home computer

This guide is for Minecraft **Java Edition 1.21.11** with the **Fabric** loader.

## What you need

- A Minecraft Java Edition account that owns the game (the same one you use with the official launcher).
- **Java 21** or newer. The launcher can install it for you.
- The mod file `mod_minecraft-1.0.0.jar`, and the **Fabric API** mod (see step 3).

## 1. Install a launcher

Use the official **Minecraft Launcher**, or one of these open-source launchers that sign in with your own Minecraft account:

- **Prism Launcher** (prismlauncher.org)
- **Modrinth App** (modrinth.com/app)

Sign in with the Microsoft account that owns Minecraft Java Edition.

## 2. Create an instance

1. Create a new instance with **Minecraft 1.21.11**.
2. Choose the **Fabric** loader. Use the latest Fabric Loader 0.20.x.
3. Start the instance once so it finishes downloading, then close it.

## 3. Add the mods

Find the instance's **mods** folder. In Prism it is under *Edit → Open mods folder*. In the Modrinth App use the instance's *Open folder* button, then open `mods`.

Copy these two files into the `mods` folder:

1. **Fabric API 0.141.6+1.21.11**, from modrinth.com/mod/fabric-api (choose the file for Minecraft 1.21.11 with Fabric).
2. **mod_minecraft-1.0.0.jar**

Do not put both in a subfolder. They must sit directly in `mods`.

### Where the jar comes from

- **Copy it** from the school computer at `C:\Users\student\mod_minecraft\build\libs\mod_minecraft-1.0.0.jar`, using a USB stick or a cloud drive. Check first that your school allows this.
- **Or build it** on the home computer. You need Git and Java 21:
  ```
  git clone -b feature/fullbright https://github.com/Hlib367/minecraft.mod.git
  cd minecraft.mod
  ./gradlew build
  ```
  On Windows use `gradlew.bat build`. The jar appears in `build\libs\`. This is the same version as the school computer's jar, with Fullbright included.

## 4. Start the game and test

Launch the instance and join a single-player world. Then check:

- **HUD:** counters (FPS, ping, CPS, coordinates, biome, time) appear in the top-left corner.
- **Editor:** press **Right Shift**. Drag elements to move them, scroll over one to resize it, press `[` / `]` for opacity, `T` for theme, `L` for low-performance mode. Press **Esc** to save.
- **Potion icons:** drink a potion (or use a command such as `/effect give @s minecraft:night_vision`). The effect shows its icon next to its name.
- **Fullbright:** go into a dark cave. Press **G**. Dark areas should become visible. Press G again to turn it off.

If Fullbright does nothing, the game log will not show an error by design. Tell me what you saw.

## 5. If something goes wrong

- **Game won't start, or the mod is missing:** check that the instance is **1.21.11** with **Fabric**, and that Fabric API is in the `mods` folder.
- **Crash report:** open `logs\latest.log` in the instance folder. Send me the first lines that mention `Exception` or `mod_minecraft`.
- **Keys don't respond:** check *Options → Controls* for conflicts with G, Right Shift, `[`, `]`, `T` or `L`.
- **HUD settings reset:** the saved layout is in `config\mod_minecraft_hud.json` inside the instance folder.

## Notes

- The mod needs Fabric API. Without it, the game will refuse to start the mod.
- Reserved mods from the plan (Waystones, Simple Voice Chat, Xaero's Minimap) are not included. Install them separately if you want them.
