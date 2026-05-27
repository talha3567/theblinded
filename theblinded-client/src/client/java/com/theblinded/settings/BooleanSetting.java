package com.theblinded.settings;

/**
 * Boolean setting for toggle options.
 */
public class BooleanSetting extends Setting<Boolean> {

    public BooleanSetting(String name, String description, Boolean defaultValue) {
        super(name, description, defaultValue);
    }

    public boolean isEnabled() {
        return value;
    }

    public void setEnabled(boolean enabled) {
        this.value = enabled;
    }
}
