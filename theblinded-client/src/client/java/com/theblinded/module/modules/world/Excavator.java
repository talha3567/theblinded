package com.theblinded.module.modules.world;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Excavator — excavates blocks in a shape around the player.
 * Adapted from Meteor Client's Excavator and Wurst's ExcavatorHack.
 */
public class Excavator extends Module {

    public enum Shape {
        CUBE("Cube"),
        SPHERE("Sphere"),
        TUNNEL("Tunnel");

        public final String displayName;
        Shape(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }

    private final DoubleSetting range = new DoubleSetting("Range", "Excavation range", 4.0, 1.0, 10.0);
    private final EnumSetting<Shape> shape = new EnumSetting<>("Shape", "Excavation shape", Shape.CUBE);
    private final BooleanSetting autoMine = new BooleanSetting("Auto Mine", "Automatically mine blocks", true);

    private int mineTimer = 0;

    public Excavator() {
        super("Excavator", "Excavates blocks in a shape.", Category.WORLD);
        addSetting(range);
        addSetting(shape);
        addSetting(autoMine);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!autoMine.isEnabled()) return;

        mineTimer++;
        if (mineTimer < 2) return;
        mineTimer = 0;

        BlockPos playerPos = mc.player.getBlockPos();
        int r = range.getValue().intValue();
        Direction facing = mc.player.getHorizontalFacing();

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (!shouldBreak(x, y, z, r, facing)) continue;

                    BlockPos pos = playerPos.add(x, y, z);
                    if (mc.world.getBlockState(pos).isAir()) continue;
                    if (mc.world.getBlockState(pos).getHardness(mc.world, pos) < 0) continue;

                    mc.interactionManager.updateBlockBreakingProgress(pos, Direction.UP);
                    return;
                }
            }
        }
    }

    private boolean shouldBreak(int x, int y, int z, int r, Direction facing) {
        return switch (shape.getValue()) {
            case CUBE -> true;
            case SPHERE -> x * x + y * y + z * z <= r * r;
            case TUNNEL -> {
                int forward = switch (facing) {
                    case NORTH -> -z;
                    case SOUTH -> z;
                    case EAST -> x;
                    case WEST -> -x;
                    default -> 0;
                };
                yield forward >= 0 && forward <= r && Math.abs(x) <= 1 && Math.abs(y) <= 1;
            }
        };
    }
}
