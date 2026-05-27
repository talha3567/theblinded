package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;

/**
 * FastPlace — allows placing blocks faster.
 * Inspired by Meteor Client's FastPlace.
 */
public class FastPlace extends Module {

    private final DoubleSetting speed = new DoubleSetting("Speed", "Block place speed", 1.0, 0.1, 10.0);

    public FastPlace() {
        super("FastPlace", "Allows placing blocks faster.", Category.PLAYER);
        addSetting(speed);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        // Reduce block placement delay
        int delay = (int) (10.0 / speed.getValue());
        var mainStack = mc.player.getMainHandStack();
        if (!mainStack.isEmpty()) {
            if (mc.player.getItemCooldownManager().isCoolingDown(mainStack)) {
                mc.player.getItemCooldownManager().set(mainStack, delay);
            }
        }
    }
}
