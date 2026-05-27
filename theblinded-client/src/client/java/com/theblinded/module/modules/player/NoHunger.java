package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * NoHunger — prevents hunger from decreasing.
 * Adapted from Wurst's AntiHungerHack.
 * Actual packet manipulation is in the mixin.
 */
public class NoHunger extends Module {

    public NoHunger() {
        super("NoHunger", "Prevents hunger from decreasing.", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        // Keep hunger at max
        mc.player.getHungerManager().setFoodLevel(20);
    }
}
