package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;

/**
 * Step — allows stepping up full blocks instantly.
 * Step height is applied in the LivingEntity mixin.
 */
public class Step extends Module {

    private final DoubleSetting height = new DoubleSetting("Height", "Step height in blocks", 1.0, 0.5, 3.0);

    public Step() {
        super("Step", "Allows stepping up full blocks instantly.", Category.MOVEMENT);
        addSetting(height);
    }

    public double getStepHeight() {
        return height.getValue();
    }
}
