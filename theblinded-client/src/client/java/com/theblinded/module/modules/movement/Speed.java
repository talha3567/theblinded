package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;
import net.minecraft.util.math.Vec3d;

/**
 * Speed — increases player movement speed.
 * Inspired by Meteor Client's Speed.
 */
public class Speed extends Module {

    public enum SpeedMode {
        GROUND, MOTION, STRAFE
    }

    private final DoubleSetting multiplier = new DoubleSetting("Multiplier", "Speed multiplier", 1.5, 1.0, 3.0);
    private final EnumSetting<SpeedMode> mode = new EnumSetting<>("Mode", "Speed mode", SpeedMode.GROUND);

    public Speed() {
        super("Speed", "Increases your movement speed.", Category.MOVEMENT);
        addSetting(multiplier);
        addSetting(mode);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        switch (mode.getValue()) {
            case GROUND:
                if (mc.player.isOnGround()) {
                    double speed = multiplier.getValue() * 0.1;
                    Vec3d forward = mc.player.getRotationVector(0, mc.player.getYaw());
                    mc.player.addVelocity(
                        forward.x * speed,
                        0,
                        forward.z * speed
                    );
                }
                break;

            case MOTION:
                double motionSpeed = multiplier.getValue() * 0.05;
                Vec3d vel = mc.player.getVelocity();
                mc.player.setVelocity(
                    vel.x * motionSpeed,
                    vel.y,
                    vel.z * motionSpeed
                );
                break;

            case STRAFE:
                if (mc.player.isOnGround() && mc.player.input.movementForward != 0) {
                    mc.player.jump();
                }
                double strafeSpeed = multiplier.getValue() * 0.08;
                Vec3d forward2 = mc.player.getRotationVector(0, mc.player.getYaw());
                mc.player.addVelocity(
                    forward2.x * strafeSpeed,
                    0,
                    forward2.z * strafeSpeed
                );
                break;
        }
    }
}
