package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * BedAura — places and explodes beds on nearby players (for Nether/End combat).
 * Adapted from Meteor Client's BedAura.
 */
public class BedAura extends Module {

    // Range Settings
    private final DoubleSetting placeRange = new DoubleSetting("Place Range", "Range to place beds", 5.0, 1.0, 10.0);
    private final DoubleSetting breakRange = new DoubleSetting("Break Range", "Range to break beds", 5.0, 1.0, 10.0);
    
    // Damage Settings
    private final DoubleSetting minDamage = new DoubleSetting("Min Damage", "Minimum damage to place", 0.0, 0.0, 20.0);
    private final DoubleSetting maxDamage = new DoubleSetting("Max Damage", "Maximum damage to self", 20.0, 0.0, 20.0);
    
    // Timing Settings
    private final DoubleSetting placeDelay = new DoubleSetting("Place Delay", "Ticks between placements", 0.0, 0.0, 20.0);
    private final DoubleSetting breakDelay = new DoubleSetting("Break Delay", "Ticks between breaks", 0.0, 0.0, 20.0);
    
    // Behavior Settings
    private final BooleanSetting antiSuicide = new BooleanSetting("Anti Suicide", "Don't place if lethal", true);
    
    private int placeTimer = 0;
    private int breakTimer = 0;

    public BedAura() {
        super("BedAura", "Automatically places and explodes beds on nearby players.", Category.COMBAT);
        addSetting(placeRange);
        addSetting(breakRange);
        addSetting(minDamage);
        addSetting(maxDamage);
        addSetting(placeDelay);
        addSetting(breakDelay);
        addSetting(antiSuicide);
    }

    @Override
    public void onEnable() {
        placeTimer = 0;
        breakTimer = 0;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (mc.currentScreen != null) return;

        placeTimer++;
        breakTimer++;

        // First try to break existing beds
        if (breakTimer >= breakDelay.getValue()) {
            for (var blockPos : BlockPos.iterateOutwards(mc.player.getBlockPos(), 5, 5, 5)) {
                if (mc.world.getBlockState(blockPos).getBlock() != Blocks.RED_BED) continue;
                
                Vec3d bedCenter = Vec3d.ofCenter(blockPos);
                if (mc.player.getPos().distanceTo(bedCenter) > breakRange.getValue()) continue;

                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, 
                        new BlockHitResult(bedCenter, Direction.UP, blockPos, false));
                mc.player.swingHand(Hand.MAIN_HAND);
                breakTimer = 0;
                return;
            }
        }

        // Then try to place a bed near a target
        if (placeTimer >= placeDelay.getValue()) {
            if (!mc.player.getInventory().contains(Items.RED_BED.getDefaultStack())) return;

            PlayerEntity target = findTarget();
            if (target == null) return;

            BlockPos targetFeet = BlockPos.ofFloored(target.getPos());
            for (BlockPos pos : getNeighbors(targetFeet)) {
                if (!mc.world.getBlockState(pos).isAir()) continue;
                if (!mc.world.getBlockState(pos.down()).isOpaqueFullCube()) continue;
                
                Vec3d posCenter = Vec3d.ofCenter(pos);
                if (mc.player.getPos().distanceTo(posCenter) > placeRange.getValue()) continue;

                // Check damage
                double damage = estimateDamage(target, pos);
                if (damage < minDamage.getValue()) continue;
                if (antiSuicide.isEnabled() && estimateDamage(mc.player, pos) > maxDamage.getValue()) continue;

                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                        new BlockHitResult(posCenter, Direction.UP, pos.down(), false));
                placeTimer = 0;
                return;
            }
        }
    }

    private PlayerEntity findTarget() {
        PlayerEntity closest = null;
        double closestDist = placeRange.getValue();
        for (var entity : mc.world.getPlayers()) {
            if (entity == mc.player) continue;
            if (entity.isCreative()) continue;
            double dist = mc.player.distanceTo(entity);
            if (dist < closestDist) {
                closestDist = dist;
                closest = entity;
            }
        }
        return closest;
    }

    private double estimateDamage(PlayerEntity player, BlockPos bedPos) {
        // Simple damage estimation based on distance
        // Beds do less damage than crystals
        double dist = player.getPos().distanceTo(Vec3d.ofCenter(bedPos));
        if (dist > 10) return 0;
        return Math.max(0, 4 - (dist / 2.5));
    }

    private Iterable<BlockPos> getNeighbors(BlockPos center) {
        return BlockPos.iterate(center.add(-2, 0, -2), center.add(2, 0, 2));
    }
}
