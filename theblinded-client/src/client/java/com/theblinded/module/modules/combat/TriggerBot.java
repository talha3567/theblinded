package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * TriggerBot — automatically attacks entities under the crosshair.
 */
public class TriggerBot extends Module {

    private final DoubleSetting delay = new DoubleSetting("Delay", "Delay between attacks (seconds)", 0.1, 0.0, 1.0);
    private final BooleanSetting onlyPlayers = new BooleanSetting("Only Players", "Only attack players", false);
    private int timer = 0;

    public TriggerBot() {
        super("TriggerBot", "Automatically attacks when looking at an entity.", Category.COMBAT);
        addSetting(delay);
        addSetting(onlyPlayers);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.crosshairTarget == null) return;

        if (timer > 0) {
            timer--;
            return;
        }

        if (mc.crosshairTarget.getType() == HitResult.Type.ENTITY) {
            Entity entity = ((EntityHitResult) mc.crosshairTarget).getEntity();
            if (!(entity instanceof LivingEntity) || ((LivingEntity) entity).isDead()) return;
            if (onlyPlayers.isEnabled() && !(entity instanceof PlayerEntity)) return;

            mc.interactionManager.attackEntity(mc.player, entity);
            mc.player.swingHand(Hand.MAIN_HAND);
            timer = (int) (delay.getValue() * 20);
        }
    }
}
