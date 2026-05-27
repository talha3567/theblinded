package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/**
 * AutoGap — eats golden apples when health is low.
 * Adapted from Meteor Client's AutoGap.
 */
public class AutoGap extends Module {

    private final DoubleSetting healthThreshold = new DoubleSetting("Health", "Eat when health below", 14.0, 1.0, 20.0);
    private final BooleanSetting enchanted = new BooleanSetting("Enchanted Only", "Only use enchanted golden apples", false);
    private final BooleanSetting pauseOnEat = new BooleanSetting("Pause Attack", "Stop attacking while eating", true);

    public AutoGap() {
        super("AutoGap", "Automatically eats golden apples when low on health.", Category.PLAYER);
        addSetting(healthThreshold);
        addSetting(enchanted);
        addSetting(pauseOnEat);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (mc.player.getHealth() > healthThreshold.getValue()) return;
        if (pauseOnEat.isEnabled() && mc.player.isUsingItem()) return;

        int gapSlot = findGapSlot();
        if (gapSlot == -1) return;

        mc.player.getInventory().selectedSlot = gapSlot;
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
    }

    private int findGapSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            if (enchanted.isEnabled()) {
                if (stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE) return i;
            } else if (stack.getItem() == Items.GOLDEN_APPLE || stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
                return i;
            }
        }
        return -1;
    }
}
