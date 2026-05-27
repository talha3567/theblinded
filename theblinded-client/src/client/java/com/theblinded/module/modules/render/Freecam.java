package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.util.math.Vec3d;

/**
 * Freecam — detaches the camera from the player.
 * Adapted from Meteor Client's Freecam and Wurst's FreecamHack.
 */
public class Freecam extends Module {

    public double speed = 0.5;
    private Vec3d savedPos;
    private float savedYaw, savedPitch;

    public Freecam() {
        super("Freecam", "Detaches the camera from your body.", Category.RENDER);
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;
        savedPos = mc.player.getPos();
        savedYaw = mc.player.getYaw();
        savedPitch = mc.player.getPitch();
    }

    @Override
    public void onDisable() {
        if (mc.player == null || savedPos == null) return;
        mc.player.setPosition(savedPos);
        mc.player.setYaw(savedYaw);
        mc.player.setPitch(savedPitch);
        mc.player.setVelocity(Vec3d.ZERO);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        // Freeze player body, let camera move freely
        mc.player.setVelocity(Vec3d.ZERO);
        mc.player.fallDistance = 0;
    }
}
