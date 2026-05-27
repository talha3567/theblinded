package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;

/**
 * NoSlow — prevents slowdown from using items, cobwebs, soulsand, etc.
 * Enhanced with more block support.
 */
public class NoSlow extends Module {

    private final BooleanSetting items = new BooleanSetting("Items", "No slowdown from using items", true);
    private final BooleanSetting web = new BooleanSetting("Web", "No slowdown from cobweb", true);
    private final BooleanSetting soulsand = new BooleanSetting("Soul Sand", "No slowdown from soul sand", true);
    private final BooleanSetting slime = new BooleanSetting("Slime", "No slowdown from slime blocks", true);
    private final BooleanSetting powder = new BooleanSetting("Powder Snow", "No slowdown from powder snow", true);
    private final BooleanSetting berry = new BooleanSetting("Berry Bush", "No slowdown from berry bushes", true);

    public NoSlow() {
        super("NoSlow", "Prevents slowdown from items and blocks.", Category.MOVEMENT);
        addSetting(items);
        addSetting(web);
        addSetting(soulsand);
        addSetting(slime);
        addSetting(powder);
        addSetting(berry);
    }

    public boolean shouldNoSlowItems() {
        return isEnabled() && items.isEnabled();
    }

    public boolean shouldNoSlowWeb() {
        return isEnabled() && web.isEnabled();
    }

    public boolean shouldNoSlowSoulSand() {
        return isEnabled() && soulsand.isEnabled();
    }

    public boolean shouldNoSlowSlime() {
        return isEnabled() && slime.isEnabled();
    }

    public boolean shouldNoSlowPowder() {
        return isEnabled() && powder.isEnabled();
    }

    public boolean shouldNoSlowBerry() {
        return isEnabled() && berry.isEnabled();
    }
}
