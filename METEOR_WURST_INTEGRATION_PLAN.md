# Meteor & Wurst Integration Plan for TheBlinded Client

**Date**: May 27, 2026  
**Status**: In Progress  
**Target**: Integrate 100+ modules from Meteor Client 26.1.2 and Wurst Client 7.53.1

---

## Executive Summary

TheBlinded client currently has 48 modules. By integrating Meteor and Wurst, we can expand to 200+ modules with advanced features, comprehensive settings, and proven implementations.

**Key Strategy**:
- Use Meteor as primary source (more modular, better architecture)
- Use Wurst for unique features and alternative implementations
- Adapt to Minecraft 1.21.4 Fabric API
- Maintain consistent settings system (Boolean, Double, Enum)

---

## Phase 1: Core Combat Modules (CRITICAL)

### 1. KillAura (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add Meteor's advanced targeting system

**New Settings**:
- `targetMode`: Distance / Angle / Health (Priority enum)
- `maxTargets`: Max entities to track (1-10)
- `wallsRange`: Range through walls (0-10)
- `autoSwitch`: Auto-switch to best target
- `pauseOnUse`: Don't attack while using items
- `pauseOnMine`: Don't attack while mining
- `rotationMode`: Always / OnHit / None
- `shieldBreaker`: Break shields before attacking

**Implementation**: Adapt from Meteor's KillAura.java (lines 1-200)

### 2. CrystalAura (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add Meteor's placement/breaking logic

**New Settings**:
- `placeDelay`: Delay between placements (0-20 ticks)
- `breakDelay`: Delay between breaks (0-20 ticks)
- `minDamage`: Minimum damage to place crystal (0-20)
- `maxDamage`: Maximum damage to self (0-20)
- `facePlace`: Place on player face
- `antiSuicide`: Don't place if lethal
- `smartDelay`: Adaptive delay based on server lag
- `pauseOnLag`: Pause if server lagging

**Implementation**: Adapt from Meteor's CrystalAura.java

### 3. AutoTotem (NEW - ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add Meteor's smart mode with multiple damage types

**New Settings**:
- `mode`: Smart / Strict / Always
- `healthThreshold`: Health to swap totem (0-20)
- `checkFall`: Detect fall damage
- `checkExplosion`: Detect explosion damage
- `checkElytra`: Detect elytra damage
- `checkFire`: Detect fire damage
- `delay`: Delay between swaps (0-10 ticks)

**Implementation**: Adapt from Meteor's AutoTotem.java

### 4. BedAura (NEW)
**Current Status**: Does not exist  
**Implementation**: Create from Meteor's BedAura.java

**Settings**:
- `targetRange`: Range to place beds (4-20)
- `minDamage`: Minimum damage to place (0-20)
- `maxDamage`: Maximum damage to self (0-20)
- `placeDelay`: Delay between placements (0-20)
- `breakDelay`: Delay between breaks (0-20)
- `strictDirection`: Only place in specific directions
- `autoMove`: Move to optimal position

---

## Phase 2: Essential Movement Modules (HIGH PRIORITY)

### 1. Flight (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add multiple modes from Meteor

**New Settings**:
- `mode`: Creative / Vanilla / Packet / Elytra
- `speed`: Flight speed (0.1-2.0)
- `antiKick`: Prevent server kick
- `antiKickInterval`: Interval for anti-kick (20-100 ticks)
- `acceleration`: Acceleration factor (0.1-1.0)

### 2. Speed (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add Meteor's multiple modes

**New Settings**:
- `mode`: Ground / Motion / Strafe / Bhop
- `speed`: Speed multiplier (1.0-3.0)
- `acceleration`: Acceleration (0.1-1.0)
- `timer`: Game speed multiplier (0.5-2.0)

### 3. NoFall (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add more modes

**New Settings**:
- `mode`: Packet / Damage / Elytra
- `distance`: Minimum fall distance (3-20 blocks)

### 4. Spider (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add wall climbing

**New Settings**:
- `speed`: Climb speed (0.1-1.0)
- `wallClimb`: Climb any wall

### 5. Jesus (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add multiple modes

**New Settings**:
- `mode`: Solid / Bounce / Dolphin
- `speed`: Water speed (0.1-2.0)

---

## Phase 3: Player Utilities (HIGH PRIORITY)

### 1. AutoEat (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add Meteor's smart detection

**New Settings**:
- `hungerThreshold`: Hunger level to eat (0-10)
- `healthThreshold`: Health to eat (0-20)
- `eatWhileMoving`: Eat while moving
- `pauseAttack`: Pause attack while eating

### 2. AutoArmor (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add durability comparison

**New Settings**:
- `durabilityThreshold`: Swap if durability below (0-100%)
- `autoRepair`: Auto-repair in anvil
- `swapDelay`: Delay between swaps (0-10 ticks)

### 3. AutoTool (NEW)
**Current Status**: Does not exist  
**Implementation**: Create from Meteor's AutoTool.java

**Settings**:
- `switchMode`: Always / OnMine / OnAttack
- `silkTouch`: Prefer silk touch tools
- `autoRepair`: Auto-repair tools

### 4. AntiAFK (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add more modes

**New Settings**:
- `mode`: Rotate / Jump / Move / Sneak
- `interval`: Action interval (20-200 ticks)
- `randomness`: Random variation (0-100%)

### 5. AutoReconnect (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add delay and retry logic

**New Settings**:
- `delay`: Delay before reconnect (0-60 seconds)
- `maxRetries`: Max reconnect attempts (1-10)
- `autoRejoin`: Auto-rejoin same server

---

## Phase 4: Render/Visibility Modules (MEDIUM PRIORITY)

### 1. ESP (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add Meteor's advanced rendering

**New Settings**:
- `players`: Render players
- `mobs`: Render mobs
- `animals`: Render animals
- `distance`: Render distance (10-200 blocks)
- `boxMode`: Box / Outline / Both
- `color`: ESP color (RGB)
- `thickness`: Line thickness (0.5-3.0)

### 2. Tracers (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add more options

**New Settings**:
- `players`: Trace players
- `mobs`: Trace mobs
- `distance`: Trace distance (10-200 blocks)
- `color`: Tracer color (RGB)
- `thickness`: Line thickness (0.5-3.0)

### 3. Nametags (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add health display

**New Settings**:
- `players`: Show player names
- `mobs`: Show mob names
- `health`: Show health
- `distance`: Render distance (10-200 blocks)
- `scale`: Text scale (0.5-2.0)

### 4. Fullbright (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add multiple modes

**New Settings**:
- `mode`: Gamma / Lightmap / Both
- `brightness`: Brightness level (0.5-2.0)

---

## Phase 5: World Interaction Modules (MEDIUM PRIORITY)

### 1. Nuker (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add Meteor's advanced features

**New Settings**:
- `range`: Break range (3-20 blocks)
- `speed`: Break speed (1-10 blocks/sec)
- `excludeObsidian`: Don't break obsidian
- `excludeBedrock`: Don't break bedrock
- `excludeChests`: Don't break chests
- `mode`: Instant / Normal / Legit

### 2. VeinMiner (ENHANCED)
**Current Status**: Basic implementation exists  
**Enhancement**: Add more options

**New Settings**:
- `range`: Vein range (3-20 blocks)
- `maxBlocks`: Max blocks per vein (10-1000)
- `oreOnly`: Only mine ores
- `excludeObsidian`: Don't mine obsidian

### 3. Excavator (NEW)
**Current Status**: Does not exist  
**Implementation**: Create from Meteor's Excavator.java

**Settings**:
- `range`: Excavation range (3-20 blocks)
- `shape`: Sphere / Cube / Cylinder
- `excludeBlocks`: Blocks to exclude

---

## Phase 6: Advanced Features (LOWER PRIORITY)

### Additional Combat Modules
- Criticals (ENHANCED)
- Reach (ENHANCED)
- BowAimbot (ENHANCED)
- AntiKnockback (ENHANCED)
- Aimbot (ENHANCED)

### Additional Movement Modules
- Blink (ENHANCED)
- Scaffold (ENHANCED)
- SafeWalk (ENHANCED)
- Sprint (ENHANCED)
- Step (ENHANCED)
- HighJump (ENHANCED)
- NoSlow (ENHANCED)

### Additional Render Modules
- Xray (ENHANCED)
- Freecam (ENHANCED)
- ChestESP (ENHANCED)
- StorageESP (ENHANCED)
- ItemESP (ENHANCED)
- NoFog (ENHANCED)

### Additional Misc Modules
- AutoSign (ENHANCED)
- FancyChat (ENHANCED)
- NameProtect (ENHANCED)

---

## Implementation Strategy

### Step 1: Create Enhanced Module Templates
- Create base templates for each module type
- Define common settings patterns
- Establish naming conventions

### Step 2: Adapt Meteor Modules
- Read Meteor source code
- Extract core logic
- Adapt to Minecraft 1.21.4 API
- Add to TheBlinded

### Step 3: Add Wurst Unique Features
- Identify unique features in Wurst
- Integrate into corresponding modules
- Add alternative implementations

### Step 4: Testing & Optimization
- Build and test each module
- Verify settings work correctly
- Optimize performance
- Fix compilation errors

### Step 5: Documentation
- Document all settings
- Create usage guides
- Add comments to code

---

## Minecraft 1.21.4 API Adaptations

### Key Changes from Meteor/Wurst
1. **Armor API**: Use `stack.getMaxDamage() - stack.getDamage()` for durability
2. **Armor Slot**: Use `armor.getType().getEquipmentSlot().getEntitySlotId()`
3. **Item Cooldown**: Use `ItemCooldownManager.set(ItemStack, int)` not `set(Item, int)`
4. **Hunger**: Use `HungerManager.setFoodLevel()` only (no setSaturation)
5. **Entity Rendering**: Use new render event system
6. **Packet Handling**: Use new packet event system

---

## Module Count Projection

| Phase | Category | Count | Total |
|-------|----------|-------|-------|
| Current | All | 48 | 48 |
| Phase 1 | Combat | +4 | 52 |
| Phase 2 | Movement | +5 | 57 |
| Phase 3 | Player | +5 | 62 |
| Phase 4 | Render | +4 | 66 |
| Phase 5 | World | +3 | 69 |
| Phase 6 | Advanced | +30+ | 100+ |

---

## Success Criteria

✅ All Phase 1-3 modules implemented and working  
✅ All modules have proper settings  
✅ Build succeeds without errors  
✅ GUI displays all modules correctly  
✅ Settings can be modified and saved  
✅ Modules can be toggled on/off  
✅ No performance degradation  

---

## Timeline

- **Week 1**: Phase 1 (Combat) - 4 modules
- **Week 2**: Phase 2 (Movement) - 5 modules
- **Week 3**: Phase 3 (Player) - 5 modules
- **Week 4**: Phase 4-5 (Render/World) - 7 modules
- **Week 5**: Phase 6 (Advanced) - 30+ modules

---

## Notes

- Prioritize Meteor implementations (better architecture)
- Use Wurst for unique features only
- Maintain backward compatibility with existing modules
- Test each module before moving to next
- Document all changes
- Keep settings consistent across modules

