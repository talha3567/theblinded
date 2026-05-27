package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/**
 * AutoMace — automatically switches to a Mace when in a position to deal fall damage.
 */
public class AutoMace extends Module {

    private final BooleanSetting autoSwitchBack = new BooleanSetting("Auto Switch Back", "Switches back to previous item after attack", true);
    private int lastSlot = -1;

    public AutoMace() {
        super("AutoMace", "Switches to a Mace when falling to deal more damage.", Category.COMBAT);
        addSetting(autoSwitchBack);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        // Logic: if falling and near an entity, switch to mace
        if (mc.player.fallDistance > 1.5f) {
            int maceSlot = findMace();
            if (maceSlot != -1 && mc.player.getInventory().selectedSlot != maceSlot) {
                lastSlot = mc.player.getInventory().selectedSlot;
                mc.player.getInventory().selectedSlot = maceSlot;
            }
        } else if (autoSwitchBack.isEnabled() && lastSlot != -1 && mc.player.fallDistance == 0) {
            mc.player.getInventory().selectedSlot = lastSlot;
            lastSlot = -1;
        }
    }

    private int findMace() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.MACE)) return i;
        }
        return -1;
    }
}
