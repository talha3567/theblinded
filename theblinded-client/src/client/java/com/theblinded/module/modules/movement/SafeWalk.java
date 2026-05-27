package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * SafeWalk — prevents the player from walking off edges.
 * Actual sneak flag is set in the mixin.
 */
public class SafeWalk extends Module {

    public SafeWalk() {
        super("SafeWalk", "Prevents you from walking off edges.", Category.MOVEMENT);
    }
}
