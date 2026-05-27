package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;

/**
 * PearlCatch — automatically throws a pearl to escape or move quickly.
 * Usually triggered by a keybind.
 * Fixed with server-side slot synchronization.
 */
public class PearlCatch extends Module {

    public PearlCatch() {
        super("PearlCatch", "Quickly throws a pearl to escape.", Category.PLAYER);
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.player.networkHandler == null) {
            setEnabled(false);
            return;
        }

        int pearlSlot = findPearl();
        if (pearlSlot != -1) {
            int oldSlot = mc.player.getInventory().selectedSlot;

            // Switch to pearl (Client & Server)
            mc.player.getInventory().selectedSlot = pearlSlot;
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(pearlSlot));

            // Throw pearl
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);

            // Switch back (Client & Server)
            mc.player.getInventory().selectedSlot = oldSlot;
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
        }

        // Disable immediately after use
        setEnabled(false);
    }

    private int findPearl() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.ENDER_PEARL)) return i;
        }
        return -1;
    }
}
