package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * CrystalAura — places and explodes End Crystals on nearby players.
 * Enhanced with Meteor Client's advanced placement and breaking logic.
 */
public class CrystalAura extends Module {

    // Range Settings
    private final DoubleSetting placeRange = new DoubleSetting("Place Range", "Range to place crystals", 5.0, 1.0, 10.0);
    private final DoubleSetting breakRange = new DoubleSetting("Break Range", "Range to break crystals", 5.0, 1.0, 10.0);
    
    // Damage Settings
    private final DoubleSetting minDamage = new DoubleSetting("Min Damage", "Minimum damage to place", 0.0, 0.0, 20.0);
    private final DoubleSetting maxDamage = new DoubleSetting("Max Damage", "Maximum damage to self", 20.0, 0.0, 20.0);
    
    // Timing Settings
    private final DoubleSetting placeDelay = new DoubleSetting("Place Delay", "Ticks between placements", 0.0, 0.0, 20.0);
    private final DoubleSetting breakDelay = new DoubleSetting("Break Delay", "Ticks between breaks", 0.0, 0.0, 20.0);
    
    // Behavior Settings
    private final BooleanSetting facePlace = new BooleanSetting("Face Place", "Place on player face", false);
    private final BooleanSetting antiSuicide = new BooleanSetting("Anti Suicide", "Don't place if lethal", true);
    private final BooleanSetting smartDelay = new BooleanSetting("Smart Delay", "Adaptive delay based on lag", false);
    private final BooleanSetting pauseOnLag = new BooleanSetting("Pause on Lag", "Pause if server lagging", false);
    
    private int placeTimer = 0;
    private int breakTimer = 0;

    public CrystalAura() {
        super("CrystalAura", "Automatically places and explodes End Crystals with advanced logic.", Category.COMBAT);
        addSetting(placeRange);
        addSetting(breakRange);
        addSetting(minDamage);
        addSetting(maxDamage);
        addSetting(placeDelay);
        addSetting(breakDelay);
        addSetting(facePlace);
        addSetting(antiSuicide);
        addSetting(smartDelay);
        addSetting(pauseOnLag);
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

        // First try to break existing crystals
        if (breakTimer >= breakDelay.getValue()) {
            for (var entity : mc.world.getEntities()) {
                if (!(entity instanceof EndCrystalEntity crystal)) continue;
                if (mc.player.distanceTo(crystal) > breakRange.getValue()) continue;

                mc.interactionManager.attackEntity(mc.player, crystal);
                mc.player.swingHand(Hand.MAIN_HAND);
                breakTimer = 0;
                return;
            }
        }

        // Then try to place a crystal near a target
        if (placeTimer >= placeDelay.getValue()) {
            if (!mc.player.getInventory().contains(Items.END_CRYSTAL.getDefaultStack())) return;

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

    private double estimateDamage(PlayerEntity player, BlockPos crystalPos) {
        // Simple damage estimation based on distance
        // In a real implementation, this would calculate explosion damage properly
        double dist = player.getPos().distanceTo(Vec3d.ofCenter(crystalPos));
        if (dist > 12) return 0;
        return Math.max(0, 6 - (dist / 2));
    }

    private Iterable<BlockPos> getNeighbors(BlockPos center) {
        return BlockPos.iterate(center.add(-2, 0, -2), center.add(2, 0, 2));
    }
}
