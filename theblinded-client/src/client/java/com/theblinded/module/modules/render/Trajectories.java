package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;

/**
 * Trajectories — shows projectile trajectory paths.
 * Adapted from Meteor Client's Trajectories.
 */
public class Trajectories extends Module {

    private final BooleanSetting bow = new BooleanSetting("Bow", "Show bow trajectory", true);
    private final BooleanSetting pearl = new BooleanSetting("Pearl", "Show ender pearl trajectory", true);
    private final BooleanSetting potion = new BooleanSetting("Potion", "Show potion trajectory", true);
    private final DoubleSetting lineWidth = new DoubleSetting("Line Width", "Trajectory line width", 1.5, 0.5, 5.0);

    public Trajectories() {
        super("Trajectories", "Shows projectile trajectory paths.", Category.RENDER);
        addSetting(bow);
        addSetting(pearl);
        addSetting(potion);
        addSetting(lineWidth);
    }

    public boolean showBow() { return isEnabled() && bow.isEnabled(); }
    public boolean showPearl() { return isEnabled() && pearl.isEnabled(); }
    public boolean showPotion() { return isEnabled() && potion.isEnabled(); }
    public float getLineWidth() { return lineWidth.getValue().floatValue(); }
}
