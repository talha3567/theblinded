package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Direction;

/**
 * SpeedMine — increases block breaking speed.
 * Adapted from Meteor Client's SpeedMine.
 */
public class SpeedMine extends Module {

    private final DoubleSetting multiplier = new DoubleSetting("Multiplier", "Mining speed multiplier", 1.5, 1.0, 5.0);
    private final BooleanSetting instaMine = new BooleanSetting("Insta Mine", "Break blocks instantly", false);

    public SpeedMine() {
        super("SpeedMine", "Increases block breaking speed.", Category.PLAYER);
        addSetting(multiplier);
        addSetting(instaMine);
    }

    /** Used by mixins / interaction manager hooks. */
    public float getMultiplier() {
        if (!isEnabled()) return 1.0f;
        return multiplier.getValue().floatValue();
    }

    public boolean isInstaMine() {
        return isEnabled() && instaMine.isEnabled();
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (!instaMine.isEnabled()) return;
        if (!mc.interactionManager.isBreakingBlock()) return;
        if (!(mc.crosshairTarget instanceof BlockHitResult blockHit)) return;

        mc.interactionManager.updateBlockBreakingProgress(
            blockHit.getBlockPos(),
            blockHit.getSide() != null ? blockHit.getSide() : Direction.UP
        );
    }
}
