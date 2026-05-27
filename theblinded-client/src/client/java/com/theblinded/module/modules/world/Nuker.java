package com.theblinded.module.modules.world;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/**
 * Nuker — automatically breaks blocks around the player.
 * Inspired by Meteor Client's Nuker.
 */
public class Nuker extends Module {

    private final DoubleSetting range = new DoubleSetting("Range", "Block break range", 5.0, 1.0, 10.0);
    private final BooleanSetting excludeObsidian = new BooleanSetting("Exclude Obsidian", "Don't break obsidian", true);
    private final BooleanSetting excludeBedrock = new BooleanSetting("Exclude Bedrock", "Don't break bedrock", true);

    public Nuker() {
        super("Nuker", "Automatically breaks blocks around you.", Category.WORLD);
        addSetting(range);
        addSetting(excludeObsidian);
        addSetting(excludeBedrock);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        BlockPos playerPos = mc.player.getBlockPos();
        int r = (int) Math.round(range.getValue());

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    if (shouldBreakBlock(pos)) {
                        mc.interactionManager.attackBlock(pos, net.minecraft.util.math.Direction.UP);
                    }
                }
            }
        }
    }

    private boolean shouldBreakBlock(BlockPos pos) {
        if (mc.world == null) return false;

        var block = mc.world.getBlockState(pos).getBlock();

        if (block == Blocks.AIR) return false;
        if (excludeObsidian.isEnabled() && block == Blocks.OBSIDIAN) return false;
        if (excludeBedrock.isEnabled() && block == Blocks.BEDROCK) return false;

        return true;
    }
}
