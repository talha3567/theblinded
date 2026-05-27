package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Aimbot — automatically aims at nearby entities.
 * Inspired by Meteor Client's Aimbot.
 */
public class Aimbot extends Module {

    private final DoubleSetting range = new DoubleSetting("Range", "Aimbot range", 30.0, 5.0, 100.0);
    private final DoubleSetting speed = new DoubleSetting("Speed", "Rotation speed", 1.0, 0.1, 5.0);
    private final BooleanSetting onlyPlayers = new BooleanSetting("Only Players", "Only aim at players", false);
    private final BooleanSetting smoothAim = new BooleanSetting("Smooth Aim", "Smooth rotation", true);

    public Aimbot() {
        super("Aimbot", "Automatically aims at nearby entities.", Category.COMBAT);
        addSetting(range);
        addSetting(speed);
        addSetting(onlyPlayers);
        addSetting(smoothAim);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        Entity target = findTarget();
        if (target == null) return;

        aimAtEntity(target);
    }

    private Entity findTarget() {
        Entity closest = null;
        double closestDist = range.getValue() * range.getValue();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (living.isDead()) continue;
            if (onlyPlayers.isEnabled() && !(entity instanceof PlayerEntity)) continue;
            if (entity instanceof PlayerEntity player && player.isCreative()) continue;

            double dist = mc.player.squaredDistanceTo(entity);
            if (dist < closestDist) {
                closestDist = dist;
                closest = entity;
            }
        }
        return closest;
    }

    private void aimAtEntity(Entity entity) {
        double dx = entity.getX() - mc.player.getX();
        double dy = (entity.getY() + entity.getHeight() / 2.0) - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double dz = entity.getZ() - mc.player.getZ();

        double dist = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, dist));

        if (smoothAim.isEnabled()) {
            float yawDiff = targetYaw - mc.player.getYaw();
            float pitchDiff = targetPitch - mc.player.getPitch();
            double speedMult = speed.getValue();

            mc.player.setYaw(mc.player.getYaw() + (float)(yawDiff * speedMult * 0.1));
            mc.player.setPitch(mc.player.getPitch() + (float)(pitchDiff * speedMult * 0.1));
        } else {
            mc.player.setYaw(targetYaw);
            mc.player.setPitch(targetPitch);
        }
    }
}
