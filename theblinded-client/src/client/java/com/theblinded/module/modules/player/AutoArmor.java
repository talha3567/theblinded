package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import net.minecraft.item.*;
import net.minecraft.screen.slot.SlotActionType;

/**
 * AutoArmor — automatically equips the best armor from inventory.
 * Simplified for Minecraft 1.21.4
 */
public class AutoArmor extends Module {

    private final BooleanSetting replaceArmor = new BooleanSetting("Replace Armor", "Replace worse armor", true);
    private int timer = 0;

    public AutoArmor() {
        super("AutoArmor", "Automatically equips the best armor.", Category.PLAYER);
        addSetting(replaceArmor);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        timer++;
        if (timer < 10) return;
        timer = 0;

        var inv = mc.player.getInventory();
        
        // Check each armor slot (0=feet, 1=legs, 2=chest, 3=head)
        for (int armorSlot = 0; armorSlot < 4; armorSlot++) {
            var current = mc.player.getInventory().getArmorStack(armorSlot);
            int bestSlot = -1;
            int bestDurability = -1;

            // Get current armor durability
            int currentDurability = current.isEmpty() ? -1 : (current.getMaxDamage() - current.getDamage());

            // Find best armor piece for this slot
            for (int i = 0; i < 36; i++) {
                var stack = inv.getStack(i);
                if (stack.isEmpty()) continue;
                if (!(stack.getItem() instanceof ArmorItem armor)) continue;

                // Check if armor is for this slot - use durability as proxy for protection
                int durability = stack.getMaxDamage() - stack.getDamage();
                if (durability > bestDurability) {
                    bestDurability = durability;
                    bestSlot = i;
                }
            }

            // Equip if found better armor
            if (bestSlot != -1 && bestDurability > currentDurability) {
                // Click on the armor piece to equip it
                mc.interactionManager.clickSlot(
                    mc.player.playerScreenHandler.syncId,
                    bestSlot < 9 ? bestSlot + 36 : bestSlot,
                    0,
                    SlotActionType.QUICK_MOVE,
                    mc.player
                );
                return; // equip one piece per cycle
            }
        }
    }
}
