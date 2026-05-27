package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

/**
 * AutoReplenish — automatically refills hotbar stacks from the inventory.
 */
public class AutoReplenish extends Module {

    private final DoubleSetting threshold = new DoubleSetting("Threshold", "Minimum stack size to refill", 8.0, 1.0, 63.0);
    private int tickTimer = 0;

    public AutoReplenish() {
        super("AutoReplenish", "Automatically refills hotbar from inventory.", Category.PLAYER);
        addSetting(threshold);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.currentScreen != null) return;

        tickTimer++;
        if (tickTimer < 10) return;
        tickTimer = 0;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty() || !stack.isStackable()) continue;

            if (stack.getCount() <= threshold.getValue()) {
                int invSlot = findInInventory(stack);
                if (invSlot != -1) {
                    refill(invSlot, i);
                    return; // One per tick for safety
                }
            }
        }
    }

    private int findInInventory(ItemStack target) {
        for (int i = 9; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && ItemStack.areItemsEqual(stack, target)) {
                return i;
            }
        }
        return -1;
    }

    private void refill(int invSlot, int hotbarSlot) {
        if (mc.interactionManager == null) return;
        // Convert inventory slot to screen slot
        // In the inventory screen, slots 9-35 are 9-35, hotbar 0-8 are 36-44
        int screenSlot = invSlot;
        mc.interactionManager.clickSlot(0, screenSlot, 0, SlotActionType.QUICK_MOVE, mc.player);
    }
}
