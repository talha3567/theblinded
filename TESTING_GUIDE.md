# TheBlinded Client - Testing Guide

## Quick Start

### 1. Build the Mod
```bash
cd theblinded-client
.\gradlew.bat build
```

### 2. Install the JAR
- Copy `build/libs/theblinded-client-1.0.0.jar` to your Minecraft mods folder
- Location: `%APPDATA%\.minecraft\mods\` (Windows)

### 3. Launch Minecraft
- Use Modrinth Launcher or any Fabric-compatible launcher
- Select Minecraft 1.21.4 with Fabric Loader

## Testing the ClickGUI

### Opening the GUI
1. Launch Minecraft with the mod installed
2. Wait for the world to load
3. **Press Right Shift** to open the ClickGUI

### Expected Result
- A dark-themed GUI window appears with 6 category panels:
  - **Combat**: KillAura, CrystalAura, AutoTotem, Criticals, BowAimbot, Reach, AntiKnockback
  - **Movement**: Flight, NoFall, Speed, Sprint, SafeWalk, Step, Jesus, Spider, HighJump, NoSlow, Blink, Scaffold
  - **Player**: AutoEat, AutoArmor, FastPlace, NoHunger, InfiniteChat, AutoReconnect
  - **Render**: ESP, Fullbright, Tracers, Nametags, Xray, NoFog, Freecam, StorageESP, ChestESP, ItemESP
  - **World**: Nuker, AutoMine, VeinMiner, Scaffold
  - **Misc**: AntiAFK, AutoSign, FancyChat, NameProtect

### Closing the GUI
- **Press Right Shift again** to close the GUI
- Or press **Escape** to close

### Interacting with Modules
- **Left Click** on a module name to toggle it on/off
- **Right Click** on a category header to collapse/expand it
- **Drag** the category header to move panels around

## Console Output

Check the Minecraft console (F3 + T or launcher logs) for:
```
[TheBlinded Client] Initializing TheBlinded Client v1.0.0
[TheBlinded Client] TheBlinded Client initialized with 43 modules.
[TheBlinded Client] Press Right Shift to open the ClickGUI
[TheBlinded Client] ClickGUI opened
[TheBlinded Client] ClickGUI closed
```

## Troubleshooting

### GUI doesn't open
1. Check console for error messages
2. Verify the mod is loaded (look for initialization messages)
3. Try pressing Left Shift as alternative
4. Check if another mod is intercepting the key

### GUI opens but looks broken
1. Verify Minecraft window is in focus
2. Try resizing the window
3. Check graphics settings (ensure GUI rendering is enabled)

### Modules don't toggle
1. Click directly on the module name
2. Ensure the panel is not collapsed
3. Check if the module is already enabled (should show in cyan color)

## Performance Notes

- The mod uses Fabric's event system for reliable key detection
- HUD overlay shows active modules in the top-left corner
- All 43 modules are initialized but only enabled modules consume resources
- Typical performance impact: <1% CPU when idle, varies by enabled modules

## Next Steps

After confirming the GUI works:
1. Test individual module functionality
2. Configure module keybindings
3. Customize GUI theme colors (edit ClickGui.java)
4. Add module settings/options UI
