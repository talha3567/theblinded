package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * AutoTool — automatically selects the best tool when mining blocks.
 */
public class AutoTool extends Module {

    private final BooleanSetting switchBack = new BooleanSetting("Switch Back", "Switches back to previous slot", true);
    private int oldSlot = -1;
    private boolean wasMining = false;

    public AutoTool() {
        super("AutoTool", "Automatically selects the best tool for the block you're mining.", Category.PLAYER);
        addSetting(switchBack);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        if (mc.options.useKey.isPressed() || mc.options.attackKey.isPressed()) {
             if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.BLOCK) {
                 BlockHitResult bhr = (BlockHitResult) mc.crosshairTarget;
                 BlockState state = mc.world.getBlockState(bhr.getBlockPos());

                 if (!state.isAir()) {
                     int bestSlot = findBestTool(state);
                     if (bestSlot != -1 && bestSlot != mc.player.getInventory().selectedSlot) {
                         if (!wasMining) {
                             oldSlot = mc.player.getInventory().selectedSlot;
                         }
                         mc.player.getInventory().selectedSlot = bestSlot;
                         wasMining = true;
                     }
                 }
             }
        } else {
            if (wasMining && switchBack.isEnabled() && oldSlot != -1) {
                mc.player.getInventory().selectedSlot = oldSlot;
                oldSlot = -1;
            }
            wasMining = false;
        }
    }

    private int findBestTool(BlockState state) {
        int bestSlot = -1;
        float bestSpeed = 1f;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }
        return bestSlot;
    }
}
