package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

/**
 * AutoTool — switches to the best tool when breaking blocks.
 * Adapted from Meteor Client's AutoTool and Wurst's AutoToolHack.
 */
public class AutoTool extends Module {

    private final BooleanSetting switchBack = new BooleanSetting("Switch Back", "Return to previous slot after breaking", true);
    private final BooleanSetting antiBreak = new BooleanSetting("Anti Break", "Avoid using nearly broken tools", true);
    private final DoubleSetting durabilityThreshold = new DoubleSetting("Durability %", "Stop using tool below this durability", 10.0, 1.0, 50.0);

    private int previousSlot = -1;

    public AutoTool() {
        super("AutoTool", "Automatically switches to the best tool.", Category.PLAYER);
        addSetting(switchBack);
        addSetting(antiBreak);
        addSetting(durabilityThreshold);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.player.isCreative()) return;

        if (mc.interactionManager.isBreakingBlock()) {
            if (!(mc.crosshairTarget instanceof BlockHitResult blockHit)) return;
            BlockPos pos = blockHit.getBlockPos();

            if (previousSlot == -1) {
                previousSlot = mc.player.getInventory().selectedSlot;
            }

            int bestSlot = findBestTool(pos);
            if (bestSlot != -1 && bestSlot != mc.player.getInventory().selectedSlot) {
                mc.player.getInventory().selectedSlot = bestSlot;
            }
        } else if (switchBack.isEnabled() && previousSlot != -1) {
            mc.player.getInventory().selectedSlot = previousSlot;
            previousSlot = -1;
        }
    }

    private int findBestTool(BlockPos pos) {
        BlockState state = mc.world.getBlockState(pos);
        if (state.isAir()) return -1;

        float bestSpeed = 1.0f;
        int bestSlot = -1;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            if (antiBreak.isEnabled() && isNearlyBroken(stack)) continue;

            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private boolean isNearlyBroken(ItemStack stack) {
        if (!stack.isDamageable()) return false;
        int max = stack.getMaxDamage();
        int remaining = max - stack.getDamage();
        double percent = (remaining / (double) max) * 100.0;
        return percent <= durabilityThreshold.getValue();
    }

    @Override
    public void onDisable() {
        if (switchBack.isEnabled() && previousSlot != -1 && mc.player != null) {
            mc.player.getInventory().selectedSlot = previousSlot;
        }
        previousSlot = -1;
    }
}
