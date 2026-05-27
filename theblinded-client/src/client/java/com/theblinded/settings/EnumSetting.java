package com.theblinded.settings;

/**
 * Enum setting for selecting from predefined options.
 */
public class EnumSetting<E extends Enum<E>> extends Setting<E> {

    public final E[] values;

    public EnumSetting(String name, String description, E defaultValue) {
        super(name, description, defaultValue);
        this.values = defaultValue.getDeclaringClass().getEnumConstants();
    }

    public E[] getValues() {
        return values;
    }

    public int getIndex() {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == value) return i;
        }
        return 0;
    }

    public void setIndex(int index) {
        if (index >= 0 && index < values.length) {
            this.value = values[index];
        }
    }

    public E next() {
        int index = (getIndex() + 1) % values.length;
        E next = values[index];
        setValue(next);
        return next;
    }
}
