# Enhanced Modules Guide - Phase 1

## Quick Reference for New/Enhanced Modules

---

## 1. KillAura (ENHANCED)

**Category**: Combat  
**Description**: Automatically attacks nearby entities with advanced targeting

### Key Settings

| Setting | Type | Default | Range | Description |
|---------|------|---------|-------|-------------|
| Range | Double | 4.5 | 1.0-10.0 | Attack range in blocks |
| Walls Range | Double | 4.5 | 1.0-10.0 | Range through walls |
| Only Players | Boolean | false | - | Only attack players |
| Target Mode | Enum | DISTANCE | Distance/Angle/Health | How to select targets |
| Attack Speed | Double | 2.0 | 0.5-10.0 | Attacks per second |
| Rotation Mode | Enum | ALWAYS | Always/On Hit/None | When to rotate |
| Smooth Rotation | Boolean | false | - | Smooth rotation to target |
| Rotation Speed | Double | 1.0 | 0.1-5.0 | Rotation smoothness |
| Auto Switch | Boolean | true | - | Auto-switch to best target |
| Pause on Use | Boolean | true | - | Don't attack while using items |
| Shield Breaker | Boolean | false | - | Break shields before attacking |

### Usage Tips
- **Distance Mode**: Best for general combat
- **Angle Mode**: Best for quick target switching
- **Health Mode**: Best for focusing weak targets
- **Smooth Rotation**: Helps bypass anti-cheat
- **Shield Breaker**: Useful against armored players

---

## 2. CrystalAura (ENHANCED)

**Category**: Combat  
**Description**: Automatically places and explodes End Crystals on nearby players

### Key Settings

| Setting | Type | Default | Range | Description |
|---------|------|---------|-------|-------------|
| Place Range | Double | 5.0 | 1.0-10.0 | Range to place crystals |
| Break Range | Double | 5.0 | 1.0-10.0 | Range to break crystals |
| Min Damage | Double | 0.0 | 0.0-20.0 | Minimum damage to place |
| Max Damage | Double | 20.0 | 0.0-20.0 | Maximum damage to self |
| Place Delay | Double | 0.0 | 0.0-20.0 | Ticks between placements |
| Break Delay | Double | 0.0 | 0.0-20.0 | Ticks between breaks |
| Face Place | Boolean | false | - | Place on player face |
| Anti Suicide | Boolean | true | - | Don't place if lethal |
| Smart Delay | Boolean | false | - | Adaptive delay based on lag |
| Pause on Lag | Boolean | false | - | Pause if server lagging |

### Usage Tips
- **Min Damage**: Set to 3-5 to avoid wasting crystals
- **Max Damage**: Set to 10-15 to stay safe
- **Place Delay**: 0-2 for fast placement
- **Anti Suicide**: Always enable for safety
- **Face Place**: Risky but effective

---

## 3. AutoTotem (ENHANCED)

**Category**: Combat  
**Description**: Automatically keeps a Totem of Undying in your offhand

### Key Settings

| Setting | Type | Default | Range | Description |
|---------|------|---------|-------|-------------|
| Mode | Enum | SMART | Smart/Strict/Always | Totem swap mode |
| Health Threshold | Double | 10.0 | 0.5-20.0 | Health to swap totem |
| Check Fall | Boolean | true | - | Detect fall damage |
| Check Explosion | Boolean | true | - | Detect explosion damage |
| Check Fire | Boolean | true | - | Detect fire damage |
| Swap Delay | Double | 0.0 | 0.0-10.0 | Ticks between swaps |

### Usage Tips
- **Smart Mode**: Recommended for most situations
- **Strict Mode**: Only swaps when health is low
- **Always Mode**: Always keeps totem (wastes slot)
- **Health Threshold**: 8-12 is optimal
- **Check All Damage Types**: Provides best protection

---

## 4. BedAura (NEW)

**Category**: Combat  
**Description**: Automatically places and explodes beds on nearby players (Nether/End)

### Key Settings

| Setting | Type | Default | Range | Description |
|---------|------|---------|-------|-------------|
| Place Range | Double | 5.0 | 1.0-10.0 | Range to place beds |
| Break Range | Double | 5.0 | 1.0-10.0 | Range to break beds |
| Min Damage | Double | 0.0 | 0.0-20.0 | Minimum damage to place |
| Max Damage | Double | 20.0 | 0.0-20.0 | Maximum damage to self |
| Place Delay | Double | 0.0 | 0.0-20.0 | Ticks between placements |
| Break Delay | Double | 0.0 | 0.0-20.0 | Ticks between breaks |
| Anti Suicide | Boolean | true | - | Don't place if lethal |

### Usage Tips
- **Nether Combat**: Beds do 5x damage in Nether
- **End Combat**: Beds do 1x damage in End
- **Min Damage**: Set to 2-4 for Nether
- **Place Delay**: 1-3 for safe placement
- **Anti Suicide**: Always enable

---

## Comparison: Crystals vs Beds

| Feature | Crystals | Beds |
|---------|----------|------|
| Damage (Overworld) | 6 | 0 |
| Damage (Nether) | 6 | 30 |
| Damage (End) | 6 | 6 |
| Availability | End only | Crafted |
| Placement Speed | Fast | Fast |
| Durability | Single use | Single use |
| Best Use | End/Nether | Nether |

---

## Targeting Modes Explained

### Distance Mode
- Targets closest entity
- Best for general combat
- Predictable behavior
- Good for beginners

### Angle Mode
- Targets entity requiring least head movement
- Best for quick switching
- Smooth gameplay
- Good for experienced players

### Health Mode
- Targets weakest entity
- Best for focusing weak targets
- Useful for team fights
- Good for eliminating threats

---

## Rotation Modes Explained

### Always Mode
- Rotates to target every tick
- Most accurate
- Obvious to observers
- Best for PvE

### On Hit Mode
- Only rotates when attacking
- Less obvious
- Good for anti-cheat
- Recommended for PvP

### None Mode
- No rotation
- Manual aiming required
- Hardest to use
- For advanced players

---

## Anti-Cheat Tips

1. **Enable Smooth Rotation**: Reduces detection
2. **Use Pause on Use**: Looks more natural
3. **Set Reasonable Ranges**: 4-6 blocks is normal
4. **Use On Hit Rotation**: Less suspicious
5. **Add Delays**: Makes behavior more human-like

---

## Performance Optimization

### For Low-End Machines
- Disable Smooth Rotation
- Reduce Range to 4-5 blocks
- Disable Smart Delay
- Use Distance Mode

### For High-End Machines
- Enable Smooth Rotation
- Increase Range to 8-10 blocks
- Enable Smart Delay
- Use Angle Mode

---

## Common Issues & Solutions

### Issue: Module not attacking
**Solution**: 
- Check if range is sufficient
- Verify target is not creative mode
- Check if pause conditions are met

### Issue: Rotation looks unnatural
**Solution**:
- Enable Smooth Rotation
- Reduce Rotation Speed
- Use On Hit mode

### Issue: Taking too much damage
**Solution**:
- Enable Anti Suicide
- Reduce Max Damage threshold
- Increase Swap Delay for AutoTotem

### Issue: Crystals not placing
**Solution**:
- Check if you have crystals in inventory
- Verify Min Damage is not too high
- Check if Anti Suicide is blocking placement

---

## Advanced Configuration

### Aggressive Setup
```
KillAura:
  - Range: 8.0
  - Attack Speed: 5.0
  - Target Mode: Health
  - Rotation Mode: Always

CrystalAura:
  - Place Range: 8.0
  - Min Damage: 2.0
  - Place Delay: 0.0
  - Anti Suicide: true
```

### Defensive Setup
```
KillAura:
  - Range: 5.0
  - Attack Speed: 2.0
  - Target Mode: Distance
  - Rotation Mode: On Hit

AutoTotem:
  - Mode: Smart
  - Health Threshold: 8.0
  - Check All: true
```

### Balanced Setup
```
KillAura:
  - Range: 6.0
  - Attack Speed: 3.0
  - Target Mode: Angle
  - Rotation Mode: On Hit
  - Smooth Rotation: true

CrystalAura:
  - Place Range: 6.0
  - Min Damage: 3.0
  - Place Delay: 1.0
  - Anti Suicide: true
```

---

## Keybinds

Default keybinds (can be customized in GUI):
- **Right Shift**: Open/Close GUI
- **Right-Click Module**: Open Settings
- **Left-Click Module**: Toggle On/Off

---

## FAQ

**Q: Can I use multiple combat modules at once?**  
A: Yes! They work together. KillAura attacks, CrystalAura places crystals, AutoTotem keeps totem.

**Q: Will this get me banned?**  
A: Depends on server anti-cheat. Use conservative settings on public servers.

**Q: What's the best target mode?**  
A: Angle mode is most balanced. Distance for beginners, Health for advanced.

**Q: Should I enable all damage checks in AutoTotem?**  
A: Yes, more checks = better protection.

**Q: Can I use BedAura in Overworld?**  
A: Yes, but beds do no damage in Overworld, so it's useless.

---

## Version Info

- **TheBlinded Client**: 1.0.0
- **Minecraft**: 1.21.4
- **Fabric Loader**: 0.18.4+
- **Java**: 21+

---

**Last Updated**: May 27, 2026  
**Status**: Phase 1 Complete ✅

