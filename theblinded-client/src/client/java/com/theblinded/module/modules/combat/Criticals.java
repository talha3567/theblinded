package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.EnumSetting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Criticals — makes every hit a critical hit by sending fake fall packets.
 * Adapted from Meteor Client's Criticals and Wurst's CriticalsHack.
 */
public class Criticals extends Module {

    public enum CriticalMode {
        PACKET, JUMP, MOTION
    }

    private final EnumSetting<CriticalMode> mode = new EnumSetting<>("Mode", "Critical mode", CriticalMode.PACKET);
    private final BooleanSetting onlyOnGround = new BooleanSetting("Only On Ground", "Only crit when on ground", true);

    public Criticals() {
        super("Criticals", "Makes every hit a critical hit.", Category.COMBAT);
        addSetting(mode);
        addSetting(onlyOnGround);
    }

    /**
     * Called from the attack mixin before each attack.
     * Sends micro-jump packets so the server thinks the player is falling.
     */
    public void onAttack() {
        if (mc.player == null) return;
        if (onlyOnGround.isEnabled() && !mc.player.isOnGround()) return;

        switch (mode.getValue()) {
            case PACKET:
                sendCriticalPackets();
                break;
            case JUMP:
                mc.player.jump();
                break;
            case MOTION:
                mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
                break;
        }
    }

    private void sendCriticalPackets() {
        if (mc.player == null || mc.getNetworkHandler() == null) return;

        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();

        // Send packets: up slightly, then back down — triggers critical
        mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.0625, z, false, mc.player.horizontalCollision));
        mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, mc.player.horizontalCollision));
    }
}
