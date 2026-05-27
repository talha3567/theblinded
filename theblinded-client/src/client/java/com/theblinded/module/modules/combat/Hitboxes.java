package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;

/**
 * Hitboxes — expands entity hitboxes for easier hits.
 * Adapted from Meteor Client's Hitboxes.
 */
public class Hitboxes extends Module {

    private final DoubleSetting expand = new DoubleSetting("Expand", "Hitbox expansion in blocks", 0.3, 0.0, 2.0);

    public Hitboxes() {
        super("Hitboxes", "Expands entity hitboxes.", Category.COMBAT);
        addSetting(expand);
    }

    public float getExpand() {
        return isEnabled() ? expand.getValue().floatValue() : 0.0f;
    }
}
