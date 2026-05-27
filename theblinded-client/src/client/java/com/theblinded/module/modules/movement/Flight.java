package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;

/**
 * Flight — lets the player fly freely with multiple modes.
 * Adapted from Meteor Client's Flight and Wurst's FlightHack.
 */
public class Flight extends Module {

    public enum FlightMode {
        CREATIVE("Creative"),
        VANILLA("Vanilla"),
        VELOCITY("Velocity");

        public final String displayName;
        FlightMode(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }

    private final EnumSetting<FlightMode> mode = new EnumSetting<>("Mode", "Flight mode", FlightMode.CREATIVE);
    private final DoubleSetting speed = new DoubleSetting("Speed", "Flight speed", 0.1, 0.01, 1.0);
    private final BooleanSetting antiKick = new BooleanSetting("Anti-Kick", "Prevent server kick", true);
    private final DoubleSetting antiKickInterval = new DoubleSetting("Anti-Kick Interval", "Ticks between anti-kick", 40.0, 10.0, 100.0);

    private int antiKickTimer = 0;

    public Flight() {
        super("Flight", "Allows you to fly freely.", Category.MOVEMENT);
        addSetting(mode);
        addSetting(speed);
        addSetting(antiKick);
        addSetting(antiKickInterval);
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;
        if (mode.getValue() == FlightMode.CREATIVE) {
            mc.player.getAbilities().allowFlying = true;
            mc.player.getAbilities().flying = true;
        }
        mc.player.getAbilities().setFlySpeed(speed.getValue().floatValue());
    }

    @Override
    public void onDisable() {
        if (mc.player == null) return;
        if (!mc.player.isCreative() && !mc.player.isSpectator()) {
            mc.player.getAbilities().allowFlying = false;
            mc.player.getAbilities().flying = false;
        }
        mc.player.getAbilities().setFlySpeed(0.05f);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        switch (mode.getValue()) {
            case CREATIVE -> {
                mc.player.getAbilities().allowFlying = true;
                mc.player.getAbilities().flying = true;
                mc.player.getAbilities().setFlySpeed(speed.getValue().floatValue());
            }
            case VANILLA -> {
                var vel = mc.player.getVelocity();
                double s = speed.getValue();
                if (mc.options.jumpKey.isPressed()) {
                    mc.player.setVelocity(vel.x, s, vel.z);
                } else if (mc.options.sneakKey.isPressed()) {
                    mc.player.setVelocity(vel.x, -s, vel.z);
                } else if (!mc.player.isOnGround()) {
                    mc.player.setVelocity(vel.x, 0, vel.z);
                }
            }
            case VELOCITY -> {
                var forward = mc.player.getRotationVector(0, mc.player.getYaw());
                double s = speed.getValue() * 0.5;
                double vx = 0, vy = mc.player.getVelocity().y, vz = 0;

                if (mc.options.jumpKey.isPressed()) vy = s;
                else if (mc.options.sneakKey.isPressed()) vy = -s;
                else vy = 0;

                if (mc.player.input.movementForward != 0) {
                    vx = forward.x * s;
                    vz = forward.z * s;
                }
                mc.player.setVelocity(vx, vy, vz);
            }
        }

        if (antiKick.isEnabled()) {
            antiKickTimer++;
            if (antiKickTimer >= antiKickInterval.getValue()) {
                antiKickTimer = 0;
                mc.player.setVelocity(mc.player.getVelocity().x, -0.04, mc.player.getVelocity().z);
            }
        }
    }
}
