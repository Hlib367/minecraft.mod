# How to run mod_minecraft on a home computer

This guide is for Minecraft **Java Edition 1.21.11** with the **Fabric** loader.

## Test algorithm (follow in order)

Each step has a check. If a check fails, stop and go to "If something goes wrong" below.

1. **Get the jar.** Clone the repo or copy `mod_minecraft-1.0.0.jar`.
   Check: the file exists and is larger than 10 KB.
2. **Install a launcher** (Prism or Modrinth App) and sign in with your Minecraft account.
   Check: the launcher shows your account name.
3. **Create an instance:** Minecraft 1.21.11, Fabric loader, Java 21.
   Check: the instance is listed as "1.21.11" with "Fabric".
4. **Add the mods:** put Fabric API and `mod_minecraft-1.0.0.jar` directly in the `mods` folder.
   Check: both appear in the instance's mod list and are enabled.
5. **Start the game** and create a single-player world with **Allow Cheats** on.
   Check: the title screen loads and the world opens without a crash window.
6. **HUD:** look at the top-left corner.
   Check: FPS, ping, coordinates, biome and time are visible.
7. **Editor:** press Right Shift, drag one element, scroll over it to resize, press Esc, then reopen with Right Shift.
   Check: the element stays where you put it and at the new size.
8. **Potion icon:** type `/effect give @s minecraft:speed 60` in chat.
   Check: a Speed icon with a timer appears in the effects list.
9. **Fullbright:** go into a dark cave (or wait until night outside). Press G, then G again.
   Check: with G on, dark areas become visible; with G off, they go back to dark.
10. **Report:** if any check failed, open `logs\latest.log` in the instance folder and send the lines that mention `Exception` or `mod_minecraft`.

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

## Getting help from an AI when a check fails

Free AI tools can help, but they can't run the game, so they may suggest changes that don't fit this project. Use the steps below.

**Collect before you ask:**
- The step number from the test algorithm that failed, and what you saw.
- The first lines of `logs\latest.log` (in the instance folder) that mention `Exception` or `mod_minecraft`.
- Your versions: Minecraft 1.21.11, Fabric Loader 0.20.1, Fabric API 0.141.6+1.21.11, Java 21, and your launcher's name.

**Ask like this:**

> I'm running a Fabric mod for Minecraft 1.21.11 on Java 21. Step [N] of my test failed. Here is the log: [paste]. What is the likely cause, and how do I fix it?

**Privacy:** the log contains your Windows username and folder paths. Remove them before pasting. Never share your Minecraft or Microsoft login details.

**Quick fixes for common problems:**
- **Game starts without the mod:** check that the mod jar is directly in `mods`, not in a subfolder, and that Fabric API is there too.
- **"Incompatible" or "requires" errors:** the instance must be Minecraft 1.21.11 with Fabric, and Fabric API must be the 1.21.11 version.
- **Wrong Java:** use Java 21 for the instance. The launcher's instance settings let you choose it.
- **Keys don't respond:** check *Options → Controls* for conflicts with G, Right Shift, `[`, `]`, `T` or `L`.
- **Fullbright does nothing:** the mod is designed to stay silent if its hook doesn't match, so there is no error to find. Send the test result to the project author.

If an AI suggests a code change, bring the suggestion and the log back to the project chat, so it can be checked against the code before it's applied.

## Notes

- The mod needs Fabric API. Without it, the game will refuse to start the mod.
- Reserved mods from the plan (Waystones, Simple Voice Chat, Xaero's Minimap) are not included. Install them separately if you want them.
