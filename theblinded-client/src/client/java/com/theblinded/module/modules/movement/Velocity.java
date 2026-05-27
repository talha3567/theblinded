package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;

/**
 * Velocity — reduces knockback and external push.
 * Adapted from Meteor Client's Velocity and Wurst's AntiKnockbackHack.
 */
public class Velocity extends Module {

    private final DoubleSetting horizontal = new DoubleSetting("Horizontal", "Horizontal knockback multiplier", 0.0, 0.0, 1.0);
    private final DoubleSetting vertical = new DoubleSetting("Vertical", "Vertical knockback multiplier", 0.0, 0.0, 1.0);
    private final BooleanSetting explosions = new BooleanSetting("Explosions", "Reduce explosion knockback", true);
    private final BooleanSetting liquids = new BooleanSetting("Liquids", "Reduce liquid push", true);
    private final BooleanSetting entityPush = new BooleanSetting("Entity Push", "Reduce entity push", true);

    public Velocity() {
        super("Velocity", "Reduces knockback and external push.", Category.MOVEMENT);
        addSetting(horizontal);
        addSetting(vertical);
        addSetting(explosions);
        addSetting(liquids);
        addSetting(entityPush);
    }

    public double getHorizontal() {
        return isEnabled() ? horizontal.getValue() : 1.0;
    }

    public double getVertical() {
        return isEnabled() ? vertical.getValue() : 1.0;
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        if (liquids.isEnabled() && (mc.player.isTouchingWater() || mc.player.isInLava())) {
            var vel = mc.player.getVelocity();
            if (vel.y < 0 && !mc.options.jumpKey.isPressed()) {
                mc.player.setVelocity(vel.x * getHorizontal(), vel.y * getVertical(), vel.z * getHorizontal());
            }
        }

        if (entityPush.isEnabled()) {
            var vel = mc.player.getVelocity();
            if (Math.abs(vel.x) > 0.5 || Math.abs(vel.z) > 0.5) {
                mc.player.setVelocity(vel.x * getHorizontal(), vel.y * getVertical(), vel.z * getHorizontal());
            }
        }
    }
}
