package com.theblinded.module;

import com.theblinded.settings.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for all TheBlinded modules.
 * Inspired by Meteor Client's Module system.
 */
public abstract class Module {

    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name;
    public final String description;
    public final Category category;

    private boolean enabled = false;
    private int keybind = -1; // GLFW key code, -1 = none
    protected final List<Setting<?>> settings = new ArrayList<>();

    public Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    /** Called when the module is enabled. */
    public void onEnable() {}

    /** Called when the module is disabled. */
    public void onDisable() {}

    /** Called every client tick while enabled. Override in subclasses. */
    public void onTick() {}

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public int getKeybind() {
        return keybind;
    }

    public void setKeybind(int key) {
        this.keybind = key;
    }

    // Settings management
    public List<Setting<?>> getSettings() {
        return settings;
    }

    protected void addSetting(Setting<?> setting) {
        settings.add(setting);
    }

    @Override
    public String toString() {
        return name;
    }
}
