package com.theblinded.module.modules.world;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;

/**
 * Timer — increases game tick speed for faster actions.
 * Adapted from Meteor Client's Timer.
 */
public class Timer extends Module {

    private final DoubleSetting speed = new DoubleSetting("Speed", "Timer speed multiplier", 1.5, 0.1, 5.0);

    private int tickAccumulator = 0;

    public Timer() {
        super("Timer", "Increases game tick speed.", Category.WORLD);
        addSetting(speed);
    }

    public double getSpeed() {
        return isEnabled() ? speed.getValue() : 1.0;
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (speed.getValue() <= 1.0) return;

        tickAccumulator++;
        int extraTicks = (int) (speed.getValue() - 1.0);
        if (tickAccumulator % 2 == 0 && extraTicks > 0) {
            // Boost movement on extra tick cycles
            var vel = mc.player.getVelocity();
            if (mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0) {
                var forward = mc.player.getRotationVector(0, mc.player.getYaw());
                double boost = (speed.getValue() - 1.0) * 0.05;
                mc.player.addVelocity(forward.x * boost, 0, forward.z * boost);
            }
        }
    }
}
