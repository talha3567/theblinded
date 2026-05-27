package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;

/**
 * NoSlow — prevents slowdown from using items, cobwebs, soulsand, etc.
 * Actual cancellation is done in the mixin.
 */
public class NoSlow extends Module {

    private final BooleanSetting items = new BooleanSetting("Items", "No slowdown from items", true);
    private final BooleanSetting web = new BooleanSetting("Web", "No slowdown from cobweb", true);
    private final BooleanSetting soulsand = new BooleanSetting("Soul Sand", "No slowdown from soul sand", true);
    private final BooleanSetting powder = new BooleanSetting("Powder Snow", "No slowdown from powder snow", true);

    public NoSlow() {
        super("NoSlow", "Prevents slowdown from items and blocks.", Category.MOVEMENT);
        addSetting(items);
        addSetting(web);
        addSetting(soulsand);
        addSetting(powder);
    }

    public boolean shouldNoSlowItems() {
        return items.isEnabled();
    }

    public boolean shouldNoSlowWeb() {
        return web.isEnabled();
    }

    public boolean shouldNoSlowSoulSand() {
        return soulsand.isEnabled();
    }

    public boolean shouldNoSlowPowder() {
        return powder.isEnabled();
    }
}
