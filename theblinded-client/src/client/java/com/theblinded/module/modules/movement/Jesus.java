package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;

/**
 * Jesus — allows walking on water/lava.
 * Adapted from Meteor Client's Jesus and Wurst's JesusHack.
 */
public class Jesus extends Module {

    public enum JesusMode {
        SOLID("Solid"),
        BOUNCE("Bounce"),
        DOLPHIN("Dolphin");

        public final String displayName;
        JesusMode(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }

    private final EnumSetting<JesusMode> mode = new EnumSetting<>("Mode", "Jesus mode", JesusMode.SOLID);
    private final DoubleSetting speed = new DoubleSetting("Speed", "Water movement speed", 0.1, 0.01, 0.5);

    public Jesus() {
        super("Jesus", "Allows you to walk on water.", Category.MOVEMENT);
        addSetting(mode);
        addSetting(speed);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (!mc.player.isTouchingWater() && !mc.player.isInLava()) return;
        if (mc.options.sneakKey.isPressed()) return;

        var vel = mc.player.getVelocity();
        double s = speed.getValue();

        switch (mode.getValue()) {
            case SOLID -> {
                if (vel.y < 0.1) {
                    mc.player.setVelocity(vel.x, 0.1, vel.z);
                }
            }
            case BOUNCE -> {
                if (mc.player.isOnGround() || vel.y <= 0) {
                    mc.player.setVelocity(vel.x, s * 2, vel.z);
                }
            }
            case DOLPHIN -> {
                mc.player.setVelocity(vel.x, s, vel.z);
            }
        }
    }
}
