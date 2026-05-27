package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * Spider — allows climbing any wall.
 * Adapted from Wurst's SpiderHack and Meteor's Spider.
 */
public class Spider extends Module {

    public Spider() {
        super("Spider", "Allows climbing any wall.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mc.player.horizontalCollision && !mc.player.isOnGround()) {
            var vel = mc.player.getVelocity();
            mc.player.setVelocity(vel.x, 0.2, vel.z);
        }
    }
}
