package com.theblinded.module.modules.world;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * AutoMine — automatically mines the block the player is looking at.
 * Adapted from Wurst's AutoMineHack.
 */
public class AutoMine extends Module {

    public AutoMine() {
        super("AutoMine", "Automatically mines the block you look at.", Category.WORLD);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.crosshairTarget == null) return;
        if (!(mc.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult bhr)) return;

        BlockPos pos = bhr.getBlockPos();
        Direction face = bhr.getSide();

        if (mc.world.getBlockState(pos).isAir()) return;

        mc.interactionManager.updateBlockBreakingProgress(pos, face);
    }
}
