package com.theblinded.module.modules.misc;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;

/**
 * Tracers — draws lines to nearby entities.
 * Inspired by Meteor Client's Tracers.
 */
public class Tracers extends Module {

    private final DoubleSetting range = new DoubleSetting("Range", "Tracer range", 50.0, 10.0, 200.0);
    private final BooleanSetting players = new BooleanSetting("Players", "Show player tracers", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", "Show mob tracers", false);
    private final DoubleSetting thickness = new DoubleSetting("Thickness", "Line thickness", 1.0, 0.5, 5.0);

    public Tracers() {
        super("Tracers", "Draws lines to nearby entities.", Category.MISC);
        addSetting(range);
        addSetting(players);
        addSetting(mobs);
        addSetting(thickness);
    }

    @Override
    public void onTick() {
        // Rendering is handled by a separate render event listener
        // This module just stores settings
    }
}
