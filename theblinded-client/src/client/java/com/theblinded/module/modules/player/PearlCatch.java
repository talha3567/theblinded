package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;

/**
 * PearlCatch — automatically throws a pearl to escape or move quickly.
 * Enhanced with Auto Void protection.
 */
public class PearlCatch extends Module {

    private final BooleanSetting autoVoid = new BooleanSetting("Auto Void", "Throw pearl when falling into void", true);

    public PearlCatch() {
        super("PearlCatch", "Quickly throws a pearl to escape.", Category.PLAYER);
        addSetting(autoVoid);
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.player.networkHandler == null) {
            setEnabled(false);
            return;
        }

        // Quick throw logic
        throwPearl();

        // Disable after manual trigger
        setEnabled(false);
    }

    @Override
    public void onTick() {
        if (!autoVoid.isEnabled()) return;
        if (mc.player == null) return;

        if (mc.player.getY() < mc.world.getBottomY() && mc.player.getVelocity().y < 0) {
            throwPearl();
        }
    }

    private void throwPearl() {
        if (mc.player == null || mc.player.networkHandler == null) return;

        int pearlSlot = findPearl();
        if (pearlSlot != -1) {
            int oldSlot = mc.player.getInventory().selectedSlot;

            // Switch to pearl
            mc.player.getInventory().selectedSlot = pearlSlot;
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(pearlSlot));

            // Throw pearl
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);

            // Switch back
            mc.player.getInventory().selectedSlot = oldSlot;
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
        }
    }

    private int findPearl() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.ENDER_PEARL)) return i;
        }
        return -1;
    }
}
