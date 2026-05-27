package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.hit.HitResult;

/**
 * MaceDMG — increases Mace damage by simulating a fall.
 * Adapted from Wurst Client.
 */
public class MaceDMG extends Module {

    private final DoubleSetting fallDistance = new DoubleSetting("Fall Distance", "Simulated fall distance", 22.36, 1.0, 50.0);
    private final BooleanSetting autoCritical = new BooleanSetting("Auto Critical", "Forces a critical hit", true);

    public MaceDMG() {
        super("MaceDMG", "Increases Mace damage by simulating a fall.", Category.COMBAT);
        addSetting(fallDistance);
        addSetting(autoCritical);
    }

    public void onAttack() {
        if (!isEnabled()) return;
        if (mc.player == null || mc.world == null) return;

        // Check if player is holding a mace
        if (!mc.player.getMainHandStack().isOf(Items.MACE)) return;

        // Check if looking at an entity
        if (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.ENTITY) return;

        // Simulate fall packets
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();

        // Send multiple small movement packets to "prepare" the server? (as seen in Wurst)
        for (int i = 0; i < 4; i++) {
            sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
        }

        // Send the "high" packet
        sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + fallDistance.getValue(), z, false, false));

        // Return to ground
        sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
    }

    private void sendPacket(PlayerMoveC2SPacket packet) {
        if (mc.player != null && mc.player.networkHandler != null) {
            mc.player.networkHandler.sendPacket(packet);
        }
    }
}
