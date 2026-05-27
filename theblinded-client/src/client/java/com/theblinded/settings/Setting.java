package com.theblinded.settings;

/**
 * Base class for module settings.
 * Inspired by Meteor Client's setting system.
 */
public abstract class Setting<T> {

    public final String name;
    public final String description;
    protected T value;
    protected T defaultValue;

    public Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public void reset() {
        this.value = defaultValue;
    }

    @Override
    public String toString() {
        return name + ": " + value;
    }
}
