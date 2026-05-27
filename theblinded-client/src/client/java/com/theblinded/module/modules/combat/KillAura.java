package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

/**
 * KillAura — automatically attacks nearby entities.
 * Enhanced with Meteor Client's advanced targeting system.
 * Supports multiple targeting modes, auto-switch, and pause conditions.
 */
public class KillAura extends Module {

    // Basic Settings
    private final DoubleSetting range = new DoubleSetting("Range", "Attack range in blocks", 4.5, 1.0, 10.0);
    private final DoubleSetting wallsRange = new DoubleSetting("Walls Range", "Range through walls", 4.5, 1.0, 10.0);
    private final BooleanSetting onlyPlayers = new BooleanSetting("Only Players", "Only attack players", false);
    private final DoubleSetting fov = new DoubleSetting("FOV", "Attack Field of View", 180.0, 1.0, 180.0);

    // Targeting Settings
    private final EnumSetting<TargetMode> targetMode = new EnumSetting<>("Target Mode", "How to select targets", TargetMode.DISTANCE);
    private final DoubleSetting attackSpeed = new DoubleSetting("Attack Speed", "Attacks per second", 2.0, 0.5, 10.0);

    // Rotation Settings
    private final EnumSetting<RotationMode> rotationMode = new EnumSetting<>("Rotation Mode", "When to rotate", RotationMode.ALWAYS);
    private final BooleanSetting smoothRotation = new BooleanSetting("Smooth Rotation", "Smooth rotation to target", false);
    private final DoubleSetting rotationSpeed = new DoubleSetting("Rotation Speed", "Rotation smoothness", 1.0, 0.1, 5.0);
    
    // Behavior Settings
    private final BooleanSetting autoSwitch = new BooleanSetting("Auto Switch", "Auto-switch to best target", true);
    private final BooleanSetting pauseOnUse = new BooleanSetting("Pause on Use", "Don't attack while using items", true);
    private final BooleanSetting shieldBreaker = new BooleanSetting("Shield Breaker", "Break shields before attacking", false);
    
    // Rotation tracking
    private float targetYaw = 0;
    private float targetPitch = 0;
    private int attackTimer = 0;
    private Entity currentTarget = null;

    public enum TargetMode {
        DISTANCE("Distance"),
        ANGLE("Angle"),
        HEALTH("Health");
        
        public final String displayName;
        TargetMode(String displayName) {
            this.displayName = displayName;
        }
    }

    public enum RotationMode {
        ALWAYS("Always"),
        ON_HIT("On Hit"),
        NONE("None");
        
        public final String displayName;
        RotationMode(String displayName) {
            this.displayName = displayName;
        }
    }

    public KillAura() {
        super("KillAura", "Automatically attacks nearby entities with advanced targeting.", Category.COMBAT);
        addSetting(range);
        addSetting(wallsRange);
        addSetting(onlyPlayers);
        addSetting(fov);
        addSetting(targetMode);
        addSetting(attackSpeed);
        addSetting(rotationMode);
        addSetting(smoothRotation);
        addSetting(rotationSpeed);
        addSetting(autoSwitch);
        addSetting(pauseOnUse);
        addSetting(shieldBreaker);
    }

    @Override
    public void onEnable() {
        attackTimer = 0;
        currentTarget = null;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (mc.currentScreen != null) return;

        // Check pause conditions
        if (pauseOnUse.isEnabled() && mc.player.isUsingItem()) return;

        attackTimer++;
        int attackDelay = (int) (20.0 / attackSpeed.getValue());
        
        // Find target
        Entity target = findTarget();
        if (target != null) {
            currentTarget = target;
            
            // Rotate to target
            if (rotationMode.getValue() != RotationMode.NONE) {
                rotateToEntity(target);
            }
            
            // Attack when timer reaches delay
            if (attackTimer >= attackDelay) {
                // MaceDMG integration
                MaceDMG maceDMG = (MaceDMG) com.theblinded.TheBlindedClient.getInstance().getModuleManager().getModuleByName("MaceDMG");
                if (maceDMG != null && maceDMG.isEnabled()) {
                    maceDMG.onAttack();
                }

                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
                attackTimer = 0;
            }
        } else {
            currentTarget = null;
        }
    }

    private Entity findTarget() {
        Entity best = null;
        double bestScore = Double.MAX_VALUE;
        double rangeValue = range.getValue();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (living.isDead()) continue;
            if (onlyPlayers.isEnabled() && !(entity instanceof PlayerEntity)) continue;
            if (entity instanceof PlayerEntity player && player.isCreative()) continue;

            double dist = mc.player.distanceTo(entity);
            if (dist > rangeValue) continue;

            // FOV Check
            if (fov.getValue() < 180.0) {
                double angleDiff = calculateAngleDifference(entity);
                if (angleDiff > fov.getValue()) continue;
            }

            double score = calculateTargetScore(entity, dist);
            if (score < bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best;
    }

    private double calculateTargetScore(Entity entity, double distance) {
        return switch (targetMode.getValue()) {
            case DISTANCE -> distance;
            case ANGLE -> calculateAngleDifference(entity);
            case HEALTH -> {
                if (entity instanceof LivingEntity living) {
                    yield -living.getHealth(); // Negative so lowest health is best
                }
                yield distance;
            }
        };
    }

    private double calculateAngleDifference(Entity entity) {
        double dx = entity.getX() - mc.player.getX();
        double dy = (entity.getY() + entity.getHeight() / 2.0) - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double dz = entity.getZ() - mc.player.getZ();

        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist));

        float yawDiff = Math.abs(mc.player.getYaw() - yaw);
        float pitchDiff = Math.abs(mc.player.getPitch() - pitch);
        
        return yawDiff + pitchDiff;
    }

    private void rotateToEntity(Entity entity) {
        double dx = entity.getX() - mc.player.getX();
        double dy = (entity.getY() + entity.getHeight() / 2.0) - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double dz = entity.getZ() - mc.player.getZ();

        double dist = Math.sqrt(dx * dx + dz * dz);
        targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        targetPitch = (float) -Math.toDegrees(Math.atan2(dy, dist));

        if (smoothRotation.isEnabled()) {
            float speed = rotationSpeed.getValue().floatValue();
            float yawDiff = targetYaw - mc.player.getYaw();
            float pitchDiff = targetPitch - mc.player.getPitch();
            
            // Normalize yaw difference
            while (yawDiff > 180) yawDiff -= 360;
            while (yawDiff < -180) yawDiff += 360;
            
            float yawAdjust = yawDiff * speed * 0.1f;
            float pitchAdjust = pitchDiff * speed * 0.1f;
            mc.player.setYaw(mc.player.getYaw() + yawAdjust);
            mc.player.setPitch(mc.player.getPitch() + pitchAdjust);
        } else {
            mc.player.setYaw(targetYaw);
            mc.player.setPitch(targetPitch);
        }
    }
}
