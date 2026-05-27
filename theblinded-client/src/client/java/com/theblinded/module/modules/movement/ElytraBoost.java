package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.util.math.Vec3d;

/**
 * ElytraBoost — increases speed while flying with elytra.
 */
public class ElytraBoost extends Module {

    private final DoubleSetting multiplier = new DoubleSetting("Multiplier", "Speed multiplier", 1.5, 1.0, 5.0);

    public ElytraBoost() {
        super("ElytraBoost", "Increases speed while flying with elytra.", Category.MOVEMENT);
        addSetting(multiplier);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        if (mc.player.isGliding()) {
            Vec3d vel = mc.player.getVelocity();
            double s = multiplier.getValue();
            mc.player.setVelocity(vel.x * s, vel.y, vel.z * s);
        }
    }
}
