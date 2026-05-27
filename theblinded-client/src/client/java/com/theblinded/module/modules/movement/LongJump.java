package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;

/**
 * LongJump — extended jump distance.
 * Adapted from Meteor Client's LongJump.
 */
public class LongJump extends Module {

    private final DoubleSetting boost = new DoubleSetting("Boost", "Jump boost strength", 1.5, 0.5, 5.0);
    private final BooleanSetting autoDisable = new BooleanSetting("Auto Disable", "Disable after jumping", true);

    private boolean jumped = false;

    public LongJump() {
        super("LongJump", "Extended jump distance.", Category.MOVEMENT);
        addSetting(boost);
        addSetting(autoDisable);
    }

    @Override
    public void onEnable() {
        jumped = false;
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        if (mc.player.isOnGround() && !jumped) {
            mc.player.jump();
            var forward = mc.player.getRotationVector(0, mc.player.getYaw());
            double speed = boost.getValue() * 0.3;
            mc.player.addVelocity(forward.x * speed, boost.getValue() * 0.1, forward.z * speed);
            jumped = true;
            if (autoDisable.isEnabled()) {
                setEnabled(false);
            }
        }
    }
}
