package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * NoFall — prevents fall damage by sending onGround=true packets.
 * Adapted from Meteor Client's NoFall and Wurst's NoFallHack.
 */
public class NoFall extends Module {

    private final BooleanSetting packet = new BooleanSetting("Packet Mode", "Use packet spoofing", true);
    private final BooleanSetting damage = new BooleanSetting("Damage Mode", "Reduce fall damage", false);

    public NoFall() {
        super("NoFall", "Prevents fall damage.", Category.MOVEMENT);
        addSetting(packet);
        addSetting(damage);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mc.player.getAbilities().creativeMode) return;

        // Damage mode: reduce fall distance
        if (damage.isEnabled() && mc.player.fallDistance > 3.0f) {
            mc.player.fallDistance = 0;
        }
    }

    /**
     * Called from the PlayerMoveC2SPacket mixin.
     * Returns true if the packet's onGround flag should be forced to true.
     */
    public boolean shouldForceGround() {
        if (!packet.isEnabled()) return false;
        if (mc.player == null) return false;
        if (mc.player.getAbilities().creativeMode) return false;
        // Only activate when actually falling fast enough to take damage
        return mc.player.getVelocity().y < -0.5 || mc.player.fallDistance > 2.0f;
    }
}
