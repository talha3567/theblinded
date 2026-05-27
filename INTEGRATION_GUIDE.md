# TheBlinded Client - Integration Guide
## Meteor Client 26.1.2 + Wurst Client 7.53.1 Module Integration

---

## ARCHITECTURE OVERVIEW

### Module Base Class Design

**Recommended Hybrid Approach:**

\\\java
public abstract class BlindedModule {
    // From Meteor
    protected final Minecraft mc;
    public final Category category;
    public final String name;
    public final String title;
    public final String description;
    public final Settings settings = new Settings();
    
    // From Wurst
    public final Keybind keybind = Keybind.none();
    public boolean chatFeedback = true;
    
    // Hybrid
    private boolean active;
    
    public BlindedModule(Category category, String name, String description) {
        this.mc = Minecraft.getInstance();
        this.category = category;
        this.name = name;
        this.title = Utils.nameToTitle(name);
        this.description = description;
    }
    
    public void toggle() {
        if (!this.active) {
            this.active = true;
            this.onActivate();
        } else {
            this.onDeactivate();
            this.active = false;
        }
    }
    
    public abstract void onActivate();
    public abstract void onDeactivate();
    public abstract void onTick();
    
    public boolean isActive() {
        return this.active;
    }
}
\\\

---

## CATEGORY STRUCTURE

### 1. COMBAT MODULES (Priority: HIGH)

#### KillAura (CRITICAL)
**Meteor Implementation:**
- Range: 0-10 blocks
- Rotation modes: None, Packet, Aim
- Priority: Distance, Angle, Health
- AutoSwitch: Weapon switching
- Settings groups: General, Targeting, Timing

**Wurst Implementation:**
- Range: 1-10 blocks
- Speed: Attack speed control
- Priority: Distance, Angle, Health
- FOV: Field of view constraint
- Damage indicator: Visual feedback

**Integration Strategy:**
\\\java
public class KillAura extends BlindedModule {
    // Meteor features
    private final Setting<Double> range;
    private final Setting<RotationMode> rotation;
    private final Setting<Boolean> autoSwitch;
    private final Setting<SortPriority> priority;
    
    // Wurst features
    private final Setting<Double> speed;
    private final Setting<Integer> fov;
    private final Setting<Boolean> damageIndicator;
    
    // Hybrid targeting
    private final Setting<Set<EntityType<?>>> entities;
    private final Setting<Boolean> ignoreNamed;
    private final Setting<Boolean> ignoreTamed;
    
    @Override
    public void onTick() {
        // Find targets using Meteor's TargetUtils
        List<Entity> targets = TargetUtils.getTargets(
            this.range.get(),
            this.entities.get()
        );
        
        // Sort by priority (Meteor)
        targets.sort(this.priority.get().comparator());
        
        // Attack with Wurst speed control
        if (!targets.isEmpty()) {
            Entity target = targets.get(0);
            this.attackEntity(target);
        }
    }
}
\\\

#### AutoTotem (CRITICAL)
**Meteor Implementation:**
- Modes: Smart, Strict
- Health threshold: 0-36 hearts
- Elytra detection
- Fall damage detection
- Explosion damage detection

**Wurst Implementation:**
- Health threshold: 0-10 hearts
- Delay: Tick-based delay
- Show counter: Display totem count

**Integration Strategy:**
\\\java
public class AutoTotem extends BlindedModule {
    private final Setting<Mode> mode; // Smart, Strict
    private final Setting<Integer> health;
    private final Setting<Integer> delay;
    private final Setting<Boolean> elytra;
    private final Setting<Boolean> fall;
    private final Setting<Boolean> explosion;
    private final Setting<Boolean> showCounter;
    
    private int totems;
    private int timer;
    
    @Override
    public void onTick() {
        FindItemResult result = InvUtils.find(Items.TOTEM_OF_UNDYING);
        this.totems = result.count();
        
        if (this.totems <= 0) return;
        
        boolean shouldEquip = false;
        
        if (this.mode.get() == Mode.Strict) {
            shouldEquip = true;
        } else if (this.mode.get() == Mode.Smart) {
            float currentHealth = this.mc.player.getHealth() + 
                                 this.mc.player.getAbsorptionAmount();
            
            boolean lowHealth = currentHealth <= this.health.get();
            boolean elytraFlying = this.elytra.get() && 
                                  this.mc.player.isFallFlying();
            boolean fallDamage = this.fall.get() && 
                                this.mc.player.fallDistance > 3.0f;
            
            shouldEquip = lowHealth || elytraFlying || fallDamage;
        }
        
        if (shouldEquip && this.timer >= this.delay.get()) {
            InvUtils.move().from(result.slot()).toOffhand();
            this.timer = 0;
        }
        
        this.timer++;
    }
    
    @Override
    public String getInfoString() {
        if (this.showCounter.get()) {
            return "[" + this.totems + "]";
        }
        return null;
    }
}
\\\

#### AutoArmor
**Features to Integrate:**
- Auto-equips best armor
- Durability checking
- Enchantment prioritization
- Protection level calculation

#### Criticals
**Features to Integrate:**
- Enhanced critical hit damage
- Packet-based criticals
- Timing optimization

---

### 2. MOVEMENT MODULES (Priority: HIGH)

#### Flight (CRITICAL)
**Meteor Implementation:**
- Modes: Abilities, Velocity
- Speed: 0.0-1.0+
- Vertical speed matching
- AntiKick: Packet, Normal
- Delay/OffTime configuration

**Wurst Implementation:**
- Horizontal speed: 0.05-10.0
- Vertical speed: 0.05-5.0
- Anti-Kick: Interval + Distance
- Scroll to change speed
- Show speed in HackList

**Integration Strategy:**
\\\java
public class Flight extends BlindedModule {
    private final Setting<Mode> mode; // Abilities, Velocity
    private final Setting<Double> horizontalSpeed;
    private final Setting<Double> verticalSpeed;
    private final Setting<Boolean> verticalSpeedMatch;
    private final Setting<AntiKickMode> antiKickMode;
    private final Setting<Integer> antiKickInterval;
    private final Setting<Double> antiKickDistance;
    
    private int antiKickTimer;
    
    @Override
    public void onActivate() {
        if (this.mode.get() == Mode.Abilities) {
            this.mc.player.getAbilities().flying = true;
            this.mc.player.getAbilities().mayfly = true;
        }
    }
    
    @Override
    public void onTick() {
        Vec3 velocity = this.mc.player.getDeltaMovement();
        
        // Handle horizontal movement
        if (this.mc.options.keyUp.isDown()) {
            velocity = velocity.add(0, 0, -this.horizontalSpeed.get());
        }
        if (this.mc.options.keyDown.isDown()) {
            velocity = velocity.add(0, 0, this.horizontalSpeed.get());
        }
        
        // Handle vertical movement
        if (this.mc.options.keyJump.isDown()) {
            velocity = velocity.add(0, this.verticalSpeed.get(), 0);
        }
        if (this.mc.options.keyShift.isDown()) {
            velocity = velocity.add(0, -this.verticalSpeed.get(), 0);
        }
        
        this.mc.player.setDeltaMovement(velocity);
        
        // Anti-kick
        if (this.antiKickMode.get() == AntiKickMode.Packet) {
            this.antiKickTimer++;
            if (this.antiKickTimer >= this.antiKickInterval.get()) {
                this.mc.player.setPos(
                    this.mc.player.getX(),
                    this.mc.player.getY() - this.antiKickDistance.get(),
                    this.mc.player.getZ()
                );
                this.antiKickTimer = 0;
            }
        }
    }
}
\\\

#### Scaffold
**Features to Integrate:**
- Block placement walking
- Fast tower mode
- Auto-switch blocks
- Rotation support
- Air placement

#### NoFall
**Features to Integrate:**
- Fall damage prevention
- Packet-based
- Velocity modification

---

### 3. PLAYER MODULES (Priority: MEDIUM)

#### AutoEat
**Features to Integrate:**
- Auto-eating food
- Health threshold
- Hunger level checking
- Slot management

#### AutoFish
**Features to Integrate:**
- Automatic fishing
- Rod detection
- Bite detection
- Loot collection

#### AutoMend
**Features to Integrate:**
- Auto-mending items
- Experience level checking
- Item durability tracking

---

### 4. RENDER MODULES (Priority: HIGH)

#### ESP (CRITICAL)
**Meteor Implementation:**
- Modes: Shader, Glow, Wireframe
- ColorModes: EntityType, Distance, Health
- Entity filtering
- Outline width
- Glow multiplier
- Fill opacity

**Wurst Implementation:**
- Style settings (boxes, lines, both)
- Group management
- Color customization
- Line/box rendering

**Integration Strategy:**
\\\java
public class ESP extends BlindedModule {
    private final Setting<Mode> mode; // Shader, Glow, Wireframe
    private final Setting<ESPColorMode> colorMode;
    private final Setting<ShapeMode> shapeMode;
    private final Setting<Integer> outlineWidth;
    private final Setting<Double> glowMultiplier;
    private final Setting<Double> fillOpacity;
    private final Setting<Set<EntityType<?>>> entities;
    
    private final Setting<SettingColor> playersColor;
    private final Setting<SettingColor> animalsColor;
    private final Setting<SettingColor> monstersColor;
    private final Setting<SettingColor> targetColor;
    
    @EventHandler
    private void onRender3D(Render3DEvent event) {
        for (Entity entity : this.mc.level.entitiesForRendering()) {
            if (!this.shouldRender(entity)) continue;
            
            Color color = this.getEntityColor(entity);
            
            switch (this.mode.get()) {
                case Shader:
                    this.renderShader(entity, color);
                    break;
                case Glow:
                    this.renderGlow(entity, color);
                    break;
                case Wireframe:
                    this.renderWireframe(entity, color);
                    break;
            }
        }
    }
    
    private Color getEntityColor(Entity entity) {
        if (this.colorMode.get() == ESPColorMode.EntityType) {
            if (entity instanceof Player) {
                return this.playersColor.get();
            } else if (entity instanceof Animal) {
                return this.animalsColor.get();
            } else if (entity instanceof Monster) {
                return this.monstersColor.get();
            }
        } else if (this.colorMode.get() == ESPColorMode.Distance) {
            double distance = this.mc.player.distanceTo(entity);
            float hue = (float) (distance / 50.0) * 360.0f;
            return Color.fromHsv(hue, 1.0f, 1.0f);
        } else if (this.colorMode.get() == ESPColorMode.Health) {
            if (entity instanceof LivingEntity) {
                LivingEntity living = (LivingEntity) entity;
                float health = living.getHealth() / living.getMaxHealth();
                float hue = health * 120.0f; // Green to Red
                return Color.fromHsv(hue, 1.0f, 1.0f);
            }
        }
        return new Color(255, 255, 255, 255);
    }
}
\\\

#### Freecam
**Features to Integrate:**
- Free camera movement
- Spectator-like mode
- Position restoration
- Speed control

#### Xray
**Features to Integrate:**
- X-ray vision
- Block filtering
- Transparency control
- Highlight specific blocks

---

### 5. WORLD MODULES (Priority: MEDIUM)

#### Nuker
**Features to Integrate:**
- Block destruction
- Range control
- Block filtering
- Speed control

#### VeinMiner
**Features to Integrate:**
- Vein mining
- Block type detection
- Range limitation
- Speed control

---

## SETTINGS SYSTEM ARCHITECTURE

### Unified Settings Framework

\\\java
public abstract class Setting<T> {
    protected String name;
    protected String description;
    protected T value;
    protected T defaultValue;
    
    public abstract void fromTag(CompoundTag tag);
    public abstract CompoundTag toTag();
    
    public T get() {
        return this.value;
    }
    
    public void set(T value) {
        this.value = value;
    }
}

public class BoolSetting extends Setting<Boolean> {
    public BoolSetting(String name, String description, boolean defaultValue) {
        this.name = name;
        this.description = description;
        this.value = defaultValue;
        this.defaultValue = defaultValue;
    }
}

public class DoubleSetting extends Setting<Double> {
    private double min;
    private double max;
    private double sliderMin;
    private double sliderMax;
    
    public DoubleSetting(String name, String description, double defaultValue,
                        double min, double max) {
        this.name = name;
        this.description = description;
        this.value = defaultValue;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
    }
}

public class EnumSetting<E extends Enum<E>> extends Setting<E> {
    private Class<E> enumClass;
    
    public EnumSetting(String name, String description, Class<E> enumClass,
                      E defaultValue) {
        this.name = name;
        this.description = description;
        this.enumClass = enumClass;
        this.value = defaultValue;
        this.defaultValue = defaultValue;
    }
}

public class SettingGroup {
    private String name;
    private List<Setting<?>> settings = new ArrayList<>();
    
    public <T> Setting<T> add(Setting<T> setting) {
        this.settings.add(setting);
        return setting;
    }
    
    public List<Setting<?>> getSettings() {
        return this.settings;
    }
}

public class Settings {
    private SettingGroup defaultGroup = new SettingGroup("General");
    private Map<String, SettingGroup> groups = new HashMap<>();
    
    public SettingGroup getDefaultGroup() {
        return this.defaultGroup;
    }
    
    public SettingGroup createGroup(String name) {
        SettingGroup group = new SettingGroup(name);
        this.groups.put(name, group);
        return group;
    }
}
\\\

---

## EVENT SYSTEM ARCHITECTURE

### Unified Event Bus

\\\java
public class EventBus {
    private Map<Class<?>, List<EventListener>> listeners = new HashMap<>();
    
    public <T> void subscribe(Object subscriber) {
        for (Method method : subscriber.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(EventHandler.class)) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 1) {
                    Class<?> eventType = params[0];
                    this.listeners.computeIfAbsent(eventType, k -> new ArrayList<>())
                        .add(new EventListener(subscriber, method));
                }
            }
        }
    }
    
    public <T> void post(T event) {
        List<EventListener> eventListeners = this.listeners.get(event.getClass());
        if (eventListeners != null) {
            for (EventListener listener : eventListeners) {
                try {
                    listener.method.invoke(listener.subscriber, event);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    private static class EventListener {
        Object subscriber;
        Method method;
        
        EventListener(Object subscriber, Method method) {
            this.subscriber = subscriber;
            this.method = method;
        }
    }
}

// Event classes
public class TickEvent {
    public static class Pre {}
    public static class Post {}
}

public class Render3DEvent {
    public float partialTicks;
}

public class Render2DEvent {
    public float partialTicks;
}
\\\

---

## PRIORITY IMPLEMENTATION ORDER

### Phase 1: Foundation (Week 1)
1. Module base class
2. Settings system
3. Event bus
4. Module manager

### Phase 2: Core Combat (Week 2)
1. KillAura
2. AutoTotem
3. AutoArmor
4. Criticals

### Phase 3: Core Movement (Week 3)
1. Flight
2. NoFall
3. Scaffold
4. Sprint

### Phase 4: Core Render (Week 4)
1. ESP
2. Freecam
3. Xray
4. Nametags

### Phase 5: Player Utilities (Week 5)
1. AutoEat
2. AutoFish
3. AutoMend
4. Reach

### Phase 6: World Utilities (Week 6)
1. Nuker
2. VeinMiner
3. AutoBreed
4. AutoSmelter

---

## UNIQUE FEATURES TO IMPLEMENT

### From Meteor Client
1. **Rotation System** - Advanced rotation handling
2. **Pathfinding** - Intelligent movement
3. **Friends System** - Friend management
4. **Addon System** - Plugin architecture
5. **Color System** - Advanced color management

### From Wurst Client
1. **Hack Conflicts** - Automatic mutual exclusion
2. **Search Tags** - Hack discovery
3. **Render Names** - Dynamic info display
4. **Attack Speed Slider** - Combat timing
5. **Pause on Containers** - Container awareness

---

## TESTING STRATEGY

### Unit Tests
- Settings serialization/deserialization
- Event bus functionality
- Module enable/disable

### Integration Tests
- Module interactions
- Settings persistence
- Event propagation

### Performance Tests
- Render performance
- Tick performance
- Memory usage

---

## DEPLOYMENT CHECKLIST

- [ ] All 165 Meteor modules analyzed
- [ ] All 152 Wurst hacks analyzed
- [ ] Core architecture implemented
- [ ] Phase 1 modules complete
- [ ] Phase 2 modules complete
- [ ] Phase 3 modules complete
- [ ] Phase 4 modules complete
- [ ] Phase 5 modules complete
- [ ] Phase 6 modules complete
- [ ] Testing complete
- [ ] Documentation complete
- [ ] Performance optimized

