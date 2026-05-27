package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;

/**
 * AntiKnockback — reduces or eliminates knockback received.
 * Adapted from Wurst's AntiKnockbackHack and Meteor's Velocity.
 */
public class AntiKnockback extends Module {

    private final DoubleSetting horizontal = new DoubleSetting("Horizontal", "Horizontal knockback (0=none)", 0.0, 0.0, 1.0);
    private final DoubleSetting vertical = new DoubleSetting("Vertical", "Vertical knockback (0=none)", 0.0, 0.0, 1.0);
    private final BooleanSetting onlyPlayers = new BooleanSetting("Only Players", "Only reduce player knockback", false);

    public AntiKnockback() {
        super("AntiKnockback", "Reduces knockback you receive.", Category.COMBAT);
        addSetting(horizontal);
        addSetting(vertical);
        addSetting(onlyPlayers);
    }

    /** Legacy field for mixin compatibility */
    public double strength = 0.0;

    public double getHorizontal() {
        return isEnabled() ? horizontal.getValue() : 1.0;
    }

    public double getVertical() {
        return isEnabled() ? vertical.getValue() : 1.0;
    }

    @Override
    public void onTick() {
        strength = 1.0 - horizontal.getValue();
        if (mc.player == null || !isEnabled()) return;

        var vel = mc.player.getVelocity();
        if (Math.abs(vel.x) > 0.3 || Math.abs(vel.z) > 0.3 || Math.abs(vel.y) > 0.3) {
            mc.player.setVelocity(
                vel.x * getHorizontal(),
                vel.y * getVertical(),
                vel.z * getHorizontal()
            );
        }
    }
}
