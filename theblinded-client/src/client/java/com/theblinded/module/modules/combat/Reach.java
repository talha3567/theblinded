package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;

/**
 * Reach — extends the player's attack and interaction range.
 * The actual range modification is applied via the mixin.
 */
public class Reach extends Module {

    private final DoubleSetting attackRange = new DoubleSetting("Attack Range", "Attack reach in blocks", 6.0, 3.0, 20.0);
    private final DoubleSetting interactRange = new DoubleSetting("Interact Range", "Interaction reach in blocks", 6.0, 3.0, 20.0);

    public Reach() {
        super("Reach", "Extends your attack and interaction range.", Category.COMBAT);
        addSetting(attackRange);
        addSetting(interactRange);
    }

    public double getAttackRange() {
        return attackRange.getValue();
    }

    public double getInteractRange() {
        return interactRange.getValue();
    }
}
