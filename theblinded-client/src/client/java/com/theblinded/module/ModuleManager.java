package com.theblinded.module;

import com.theblinded.module.modules.combat.*;
import com.theblinded.module.modules.movement.*;
import com.theblinded.module.modules.player.*;
import com.theblinded.module.modules.render.*;
import com.theblinded.module.modules.world.*;
import com.theblinded.module.modules.misc.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages all modules. Registers and ticks them.
 */
public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        registerModules();
    }

    private void registerModules() {
        // ── COMBAT ──────────────────────────────────────────────────────────
        register(new KillAura());
        register(new MaceDMG());
        register(new AutoMace());
        register(new Aimbot());
        register(new CrystalAura());
        register(new BedAura());
        register(new AutoTotem());
        register(new Criticals());
        register(new BowAimbot());
        register(new BowSpam());
        register(new Reach());
        register(new AntiKnockback());
        register(new AutoLog());
        register(new AutoWeapon());
        register(new Hitboxes());
        register(new Surround());
        register(new TriggerBot());

        // ── MOVEMENT ────────────────────────────────────────────────────────
        register(new Flight());
        register(new ElytraBoost());
        register(new Speed());
        register(new NoFall());
        register(new Sprint());
        register(new SafeWalk());
        register(new Step());
        register(new Jesus());
        register(new Spider());
        register(new HighJump());
        register(new NoSlow());
        register(new Blink());
        register(new Scaffold());
        register(new AutoWalk());
        register(new LongJump());
        register(new AntiVoid());
        register(new Velocity());

        // ── PLAYER ──────────────────────────────────────────────────────────
        register(new AutoEat());
        register(new PearlCatch());
        register(new AutoArmor());
        register(new AutoTool());
        register(new AutoClicker());
        register(new AutoGap());
        register(new AutoFish());
        register(new AutoReplenish());
        register(new AutoSteal());
        register(new GhostHand());
        register(new AutoRespawn());
        register(new SpeedMine());
        register(new FastPlace());
        register(new NoHunger());
        register(new InfiniteChat());
        register(new AutoReconnect());

        // ── RENDER ──────────────────────────────────────────────────────────
        register(new ESP());
        register(new Fullbright());
        register(new com.theblinded.module.modules.render.Tracers());
        register(new Nametags());
        register(new Xray());
        register(new NoFog());
        register(new Freecam());
        register(new StorageESP());
        register(new ChestESP());
        register(new ItemESP());
        register(new Zoom());
        register(new NoRender());
        register(new Trajectories());

        // ── WORLD ───────────────────────────────────────────────────────────
        register(new Nuker());
        register(new AutoMine());
        register(new VeinMiner());
        register(new Excavator());
        register(new Timer());

        // ── MISC ────────────────────────────────────────────────────────────
        register(new AntiAFK());
        register(new AutoSign());
        register(new FancyChat());
        register(new NameProtect());
        register(new BetterChat());
    }

    private void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getModulesByCategory(Category category) {
        return modules.stream()
                .filter(m -> m.category == category)
                .collect(Collectors.toList());
    }

    public Module getModuleByName(String name) {
        return modules.stream()
                .filter(m -> m.name.equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public int getEnabledCount() {
        return (int) modules.stream().filter(Module::isEnabled).count();
    }

    /** Called every client tick — ticks all enabled modules. */
    public void onTick() {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }

    /** Called on key press — toggles modules bound to that key. */
    public void onKeyPress(int keyCode) {
        for (Module module : modules) {
            if (module.getKeybind() == keyCode) {
                module.toggle();
            }
        }
    }
}
