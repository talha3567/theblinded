package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;

/**
 * HighJump — increases jump height.
 */
public class HighJump extends Module {

    private final DoubleSetting height = new DoubleSetting("Height", "Jump height multiplier", 2.0, 1.0, 5.0);
    private boolean jumped = false;

    public HighJump() {
        super("HighJump", "Increases your jump height.", Category.MOVEMENT);
        addSetting(height);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        // Detect jump (player was on ground, now in air)
        if (mc.player.isOnGround()) {
            jumped = false;
        } else if (!jumped && mc.player.getVelocity().y > 0) {
            // Apply jump boost
            double jumpVelocity = 0.42 * height.getValue();
            mc.player.setVelocity(mc.player.getVelocity().x, jumpVelocity, mc.player.getVelocity().z);
            jumped = true;
        }
    }
}
