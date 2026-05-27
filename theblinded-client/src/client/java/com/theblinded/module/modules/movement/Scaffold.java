package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Scaffold — automatically places blocks under your feet while moving.
 */
public class Scaffold extends Module {

    private final BooleanSetting tower = new BooleanSetting("Tower", "Quickly move upwards", true);

    public Scaffold() {
        super("Scaffold", "Automatically places blocks under your feet.", Category.MOVEMENT);
        addSetting(tower);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        BlockPos pos = mc.player.getBlockPos().down();
        if (mc.world.getBlockState(pos).isReplaceable()) {
            int blockSlot = findBlock();
            if (blockSlot != -1) {
                int oldSlot = mc.player.getInventory().selectedSlot;
                mc.player.getInventory().selectedSlot = blockSlot;

                placeBlock(pos);

                if (tower.isEnabled() && mc.options.jumpKey.isPressed() && !mc.player.isGliding()) {
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
                }

                mc.player.getInventory().selectedSlot = oldSlot;
            }
        }
    }

    private void placeBlock(BlockPos pos) {
        Vec3d vec = Vec3d.ofCenter(pos);
        BlockHitResult bhr = new BlockHitResult(vec, Direction.UP, pos.down(), false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, bhr);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private int findBlock() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) return i;
        }
        return -1;
    }
}
