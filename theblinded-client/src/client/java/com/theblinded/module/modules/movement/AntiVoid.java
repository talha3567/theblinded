package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.util.math.Vec3d;

/**
 * AntiVoid — prevents falling into the void.
 * Adapted from Meteor Client's AntiVoid.
 */
public class AntiVoid extends Module {

    private final DoubleSetting minY = new DoubleSetting("Min Y", "Minimum Y level before teleporting up", 0.0, -64.0, 64.0);
    private final BooleanSetting teleport = new BooleanSetting("Teleport Up", "Teleport up when near void", true);
    private final BooleanSetting glide = new BooleanSetting("Glide", "Slow fall near void", true);

    public AntiVoid() {
        super("AntiVoid", "Prevents falling into the void.", Category.MOVEMENT);
        addSetting(minY);
        addSetting(teleport);
        addSetting(glide);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        double y = mc.player.getY();
        if (y > minY.getValue()) return;

        if (teleport.isEnabled()) {
            mc.player.setPosition(mc.player.getX(), minY.getValue() + 5, mc.player.getZ());
            mc.player.setVelocity(Vec3d.ZERO);
        } else if (glide.isEnabled()) {
            var vel = mc.player.getVelocity();
            if (vel.y < 0) {
                mc.player.setVelocity(vel.x, -0.1, vel.z);
            }
        }
    }
}
