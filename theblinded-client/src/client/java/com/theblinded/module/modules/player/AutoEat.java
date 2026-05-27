package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/**
 * AutoEat — automatically eats food when hungry.
 * Adapted from Wurst's AutoEatHack and Meteor's AutoEat.
 */
public class AutoEat extends Module {

    private final DoubleSetting hungerThreshold = new DoubleSetting("Hunger Threshold", "Eat when hunger below", 16.0, 1.0, 20.0);
    private int eatTimer = 0;

    public AutoEat() {
        super("AutoEat", "Automatically eats food when hungry.", Category.PLAYER);
        addSetting(hungerThreshold);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        
        float hunger = mc.player.getHungerManager().getFoodLevel();
        if (hunger >= hungerThreshold.getValue()) {
            eatTimer = 0;
            return;
        }

        // If already eating, wait for it to finish
        if (mc.player.isUsingItem()) {
            eatTimer++;
            if (eatTimer < 32) return; // Wait for eating animation
            eatTimer = 0;
        }

        // Find food in hotbar
        int foodSlot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && isFood(stack)) {
                foodSlot = i;
                break;
            }
        }

        if (foodSlot == -1) return;

        // Switch to food slot
        int oldSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = foodSlot;

        // Use the food
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        eatTimer = 0;
    }

    private boolean isFood(ItemStack stack) {
        return stack.getItem() == Items.APPLE || 
               stack.getItem() == Items.BREAD ||
               stack.getItem() == Items.COOKED_BEEF ||
               stack.getItem() == Items.COOKED_CHICKEN ||
               stack.getItem() == Items.COOKED_PORKCHOP ||
               stack.getItem() == Items.COOKED_MUTTON ||
               stack.getItem() == Items.COOKED_SALMON ||
               stack.getItem() == Items.COOKED_COD ||
               stack.getItem() == Items.BAKED_POTATO ||
               stack.getItem() == Items.CARROT ||
               stack.getItem() == Items.GOLDEN_APPLE ||
               stack.getItem() == Items.MELON_SLICE ||
               stack.getItem() == Items.BEEF ||
               stack.getItem() == Items.CHICKEN ||
               stack.getItem() == Items.PORKCHOP ||
               stack.getItem() == Items.MUTTON ||
               stack.getItem() == Items.SALMON ||
               stack.getItem() == Items.COD;
    }

    @Override
    public void onDisable() {
        eatTimer = 0;
    }
}
