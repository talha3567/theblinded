package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.client.gui.screen.DeathScreen;

/**
 * AutoRespawn — automatically respawns after death.
 * Adapted from Meteor Client's AutoRespawn and Wurst's AutoRespawnHack.
 */
public class AutoRespawn extends Module {

    private final DoubleSetting delay = new DoubleSetting("Delay", "Ticks before respawning", 0.0, 0.0, 100.0);
    private final BooleanSetting deathCoords = new BooleanSetting("Death Coords", "Print death coordinates to chat", true);

    private int deathTimer = 0;
    private boolean wasDead = false;

    public AutoRespawn() {
        super("AutoRespawn", "Automatically respawns after death.", Category.PLAYER);
        addSetting(delay);
        addSetting(deathCoords);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        if (mc.currentScreen instanceof DeathScreen) {
            if (!wasDead && deathCoords.isEnabled() && mc.player.getBlockPos() != null) {
                var pos = mc.player.getBlockPos();
                mc.player.sendMessage(
                    net.minecraft.text.Text.literal("§c[TheBlinded] §7Died at §f" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()),
                    false
                );
            }
            wasDead = true;

            deathTimer++;
            if (deathTimer >= delay.getValue()) {
                mc.player.requestRespawn();
                mc.setScreen(null);
                deathTimer = 0;
                wasDead = false;
            }
        } else {
            wasDead = false;
            deathTimer = 0;
        }
    }
}
