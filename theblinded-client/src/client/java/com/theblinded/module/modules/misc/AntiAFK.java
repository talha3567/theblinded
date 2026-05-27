package com.theblinded.module.modules.misc;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;

/**
 * AntiAFK — prevents being kicked for AFK by rotating the player.
 * Adapted from Wurst's AntiAfkHack.
 */
public class AntiAFK extends Module {

    public enum AntiAFKMode {
        ROTATE, JUMP, MOVE
    }

    private final EnumSetting<AntiAFKMode> mode = new EnumSetting<>("Mode", "Anti-AFK mode", AntiAFKMode.ROTATE);
    private final DoubleSetting interval = new DoubleSetting("Interval", "Ticks between actions", 100.0, 20.0, 500.0);

    private int timer = 0;
    private boolean direction = true;

    public AntiAFK() {
        super("AntiAFK", "Prevents AFK kick by moving slightly.", Category.MISC);
        addSetting(mode);
        addSetting(interval);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        timer++;
        if (timer < interval.getValue()) return;
        timer = 0;

        switch (mode.getValue()) {
            case ROTATE:
                // Rotate slightly to prevent AFK detection
                float yaw = mc.player.getYaw();
                mc.player.setYaw(direction ? yaw + 5f : yaw - 5f);
                direction = !direction;
                break;

            case JUMP:
                // Jump occasionally
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }
                break;

            case MOVE:
                // Move forward slightly
                mc.player.input.movementForward = 0.1f;
                break;
        }
    }
}
