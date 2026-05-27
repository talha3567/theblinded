package com.theblinded.settings;

/**
 * Double setting for numeric values with min/max bounds.
 */
public class DoubleSetting extends Setting<Double> {

    public final double min;
    public final double max;

    public DoubleSetting(String name, String description, Double defaultValue, double min, double max) {
        super(name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.value = Math.max(min, Math.min(max, defaultValue));
    }

    @Override
    public void setValue(Double value) {
        this.value = Math.max(min, Math.min(max, value));
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getPercentage() {
        return (value - min) / (max - min);
    }

    public void setPercentage(double percentage) {
        setValue(min + (max - min) * percentage);
    }
}
