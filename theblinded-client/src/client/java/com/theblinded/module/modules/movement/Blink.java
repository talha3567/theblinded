package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Blink — buffers movement packets and sends them all at once on disable.
 * Adapted from Meteor Client's Blink and Wurst's BlinkHack.
 */
public class Blink extends Module {

    private final Deque<PlayerMoveC2SPacket> packetQueue = new ArrayDeque<>();

    public Blink() {
        super("Blink", "Buffers movement packets. Disable to teleport.", Category.MOVEMENT);
    }

    @Override
    public void onEnable() {
        packetQueue.clear();
    }

    @Override
    public void onDisable() {
        if (mc.getNetworkHandler() == null) return;
        // Flush all buffered packets
        for (PlayerMoveC2SPacket pkt : packetQueue) {
            mc.getNetworkHandler().sendPacket(pkt);
        }
        packetQueue.clear();
    }

    /**
     * Called from the mixin — returns true if the packet should be cancelled.
     */
    public boolean onPacket(PlayerMoveC2SPacket packet) {
        if (!isEnabled()) return false;
        packetQueue.add(packet);
        return true; // cancel original send
    }

    public int getQueueSize() {
        return packetQueue.size();
    }
}
