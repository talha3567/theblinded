package com.theblinded.module.modules.world;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

/**
 * VeinMiner — mines all connected blocks of the same type.
 * Adapted from Wurst's VeinMinerHack and Meteor's VeinMiner.
 */
public class VeinMiner extends Module {

    public int maxBlocks = 32;

    public VeinMiner() {
        super("VeinMiner", "Mines all connected blocks of the same type.", Category.WORLD);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.crosshairTarget == null) return;
        if (!(mc.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult bhr)) return;

        BlockPos origin = bhr.getBlockPos();
        Block targetBlock = mc.world.getBlockState(origin).getBlock();
        if (mc.world.getBlockState(origin).isAir()) return;

        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);
        visited.add(origin);
        int count = 0;

        while (!queue.isEmpty() && count < maxBlocks) {
            BlockPos pos = queue.poll();
            mc.interactionManager.updateBlockBreakingProgress(pos, Direction.UP);
            count++;

            for (Direction dir : Direction.values()) {
                BlockPos neighbor = pos.offset(dir);
                if (visited.contains(neighbor)) continue;
                if (mc.world.getBlockState(neighbor).getBlock() != targetBlock) continue;
                visited.add(neighbor);
                queue.add(neighbor);
            }
        }
    }
}
