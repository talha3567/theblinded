package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * GhostHand — allows you to interact with containers through blocks.
 * Actual logic is usually handled via mixins into MinecraftClient or World.
 * This module acts as a toggle for that mixin logic.
 */
public class GhostHand extends Module {

    public GhostHand() {
        super("GhostHand", "Interact with containers through blocks.", Category.PLAYER);
    }
}
