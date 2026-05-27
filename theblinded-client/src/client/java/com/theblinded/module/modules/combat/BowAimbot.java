package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;

/**
 * BowAimbot — automatically aims at the nearest entity when using a bow.
 * Adapted from Meteor Client's BowAimbot and Wurst's BowAimbotHack.
 */
public class BowAimbot extends Module {

    public double range = 60.0;

    public BowAimbot() {
        super("BowAimbot", "Automatically aims at entities when using a bow.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        var held = mc.player.getMainHandStack();
        boolean usingBow = held.getItem() instanceof BowItem || held.getItem() instanceof CrossbowItem;
        if (!usingBow) return;
        if (!mc.player.isUsingItem()) return;

        Entity target = findTarget();
        if (target == null) return;

        aimAt(target);
    }

    private Entity findTarget() {
        Entity closest = null;
        double closestDist = range * range;
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (living.isDead()) continue;
            double dist = mc.player.squaredDistanceTo(entity);
            if (dist < closestDist) {
                closestDist = dist;
                closest = entity;
            }
        }
        return closest;
    }

    private void aimAt(Entity target) {
        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getHeight() / 2.0) - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double dz = target.getZ() - mc.player.getZ();

        // Simple gravity compensation for bow
        double dist = Math.sqrt(dx * dx + dz * dz);
        double gravity = 0.006;
        double pitchOffset = Math.toDegrees(Math.atan(gravity * dist * dist / (2.0)));

        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist)) - (float) pitchOffset;

        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
    }
}
