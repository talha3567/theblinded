package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;

/**
 * Fullbright — increases brightness to see in the dark.
 * Inspired by Meteor Client's Fullbright.
 */
public class Fullbright extends Module {

    private final DoubleSetting brightness = new DoubleSetting("Brightness", "Screen brightness", 1.0, 0.0, 2.0);
    private float originalGamma = 1.0f;

    public Fullbright() {
        super("Fullbright", "Increases brightness to see in the dark.", Category.RENDER);
        addSetting(brightness);
    }

    @Override
    public void onEnable() {
        if (mc.options == null) return;
        originalGamma = mc.options.getGamma().getValue().floatValue();
    }

    @Override
    public void onDisable() {
        if (mc.options == null) return;
        mc.options.getGamma().setValue((double) originalGamma);
    }

    @Override
    public void onTick() {
        if (mc.options == null) return;
        mc.options.getGamma().setValue(brightness.getValue());
    }
}
