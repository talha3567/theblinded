package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * NoFog — removes all fog effects.
 * Adapted from Wurst's NoFogHack and Meteor's NoRender.
 * Fog cancellation is done in the GameRenderer mixin.
 */
public class NoFog extends Module {

    public NoFog() {
        super("NoFog", "Removes fog effects.", Category.RENDER);
    }
}
