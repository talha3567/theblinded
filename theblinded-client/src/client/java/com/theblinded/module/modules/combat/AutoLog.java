package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;
import net.minecraft.text.Text;

/**
 * AutoLog — disconnects when health is low or danger detected.
 * Adapted from Meteor Client's AutoLog and Wurst's AutoLeaveHack.
 */
public class AutoLog extends Module {

    public enum LogMode {
        DISCONNECT("Disconnect"),
        QUIT("Quit Game");

        public final String displayName;
        LogMode(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }

    private final DoubleSetting health = new DoubleSetting("Health", "Log out when health at or below", 6.0, 0.0, 19.0);
    private final DoubleSetting totemPops = new DoubleSetting("Totem Pops", "Log after this many totem pops (0=off)", 0.0, 0.0, 10.0);
    private final BooleanSetting toggleOff = new BooleanSetting("Toggle Off", "Disable after logging out", true);
    private final EnumSetting<LogMode> mode = new EnumSetting<>("Mode", "How to leave", LogMode.DISCONNECT);

    private int pops = 0;
    private float lastHealth = 20.0f;

    public AutoLog() {
        super("AutoLog", "Automatically disconnects when in danger.", Category.COMBAT);
        addSetting(health);
        addSetting(totemPops);
        addSetting(toggleOff);
        addSetting(mode);
    }

    @Override
    public void onEnable() {
        pops = 0;
        lastHealth = mc.player != null ? mc.player.getHealth() : 20.0f;
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (health.getValue() <= 0) return;

        float currentHealth = mc.player.getHealth();

        // Detect totem pop (health jumped back up after being low)
        if (lastHealth <= 4.0f && currentHealth > lastHealth + 5.0f) {
            pops++;
        }
        lastHealth = currentHealth;

        if (totemPops.getValue() > 0 && pops >= totemPops.getValue()) {
            disconnect("Popped " + pops + " totems");
            return;
        }

        if (currentHealth > 0 && currentHealth <= health.getValue()) {
            disconnect("Health too low (" + String.format("%.1f", currentHealth) + ")");
        }
    }

    private void disconnect(String reason) {
        if (mode.getValue() == LogMode.QUIT) {
            mc.scheduleStop();
        } else if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().getConnection().disconnect(Text.literal("[TheBlinded] AutoLog: " + reason));
        }
        if (toggleOff.isEnabled()) {
            setEnabled(false);
        }
    }
}
