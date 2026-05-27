package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Scaffold — automatically places blocks under the player.
 * Adapted from Meteor Client's Scaffold and Wurst's ScaffoldWalkHack.
 */
public class Scaffold extends Module {

    public Scaffold() {
        super("Scaffold", "Automatically places blocks under you.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        BlockPos below = mc.player.getBlockPos().down();
        if (!mc.world.getBlockState(below).isAir()) return;

        // Find a block item in hotbar
        int slot = findBlockSlot();
        if (slot == -1) return;

        int prevSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = slot;

        // Look down to place
        float prevPitch = mc.player.getPitch();
        mc.player.setPitch(90f);

        BlockPos placePos = below;
        Vec3d hitVec = Vec3d.ofCenter(placePos).add(0, 0.5, 0);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                new BlockHitResult(hitVec, Direction.UP, placePos, false));

        mc.player.setPitch(prevPitch);
        mc.player.getInventory().selectedSlot = prevSlot;
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            var stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
                return i;
            }
        }
        return -1;
    }
}
