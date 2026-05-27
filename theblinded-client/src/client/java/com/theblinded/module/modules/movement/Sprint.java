package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * Sprint — forces the player to always sprint.
 */
public class Sprint extends Module {

    public Sprint() {
        super("Sprint", "Always sprints.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mc.player.forwardSpeed > 0) {
            mc.player.setSprinting(true);
        }
    }
}
