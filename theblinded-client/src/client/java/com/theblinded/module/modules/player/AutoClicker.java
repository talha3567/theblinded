package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * AutoClicker — automatically clicks at a set CPS.
 * Adapted from Meteor Client's AutoClicker.
 */
public class AutoClicker extends Module {

    private final DoubleSetting cps = new DoubleSetting("CPS", "Clicks per second", 10.0, 1.0, 20.0);
    private final BooleanSetting leftClick = new BooleanSetting("Left Click", "Auto left click", true);
    private final BooleanSetting rightClick = new BooleanSetting("Right Click", "Auto right click", false);
    private final BooleanSetting onlyInCombat = new BooleanSetting("In Combat Only", "Only click when crosshair on entity", false);

    private int clickTimer = 0;

    public AutoClicker() {
        super("AutoClicker", "Automatically clicks at a set CPS.", Category.PLAYER);
        addSetting(cps);
        addSetting(leftClick);
        addSetting(rightClick);
        addSetting(onlyInCombat);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;

        clickTimer++;
        int delay = Math.max(1, (int) (20.0 / cps.getValue()));
        if (clickTimer < delay) return;
        clickTimer = 0;

        if (onlyInCombat.isEnabled()) {
            HitResult hit = mc.crosshairTarget;
            if (hit == null || hit.getType() != HitResult.Type.ENTITY) return;
        }

        if (leftClick.isEnabled()) {
            if (mc.crosshairTarget instanceof EntityHitResult entityHit) {
                mc.interactionManager.attackEntity(mc.player, entityHit.getEntity());
            }
            mc.player.swingHand(Hand.MAIN_HAND);
        }

        if (rightClick.isEnabled()) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        }
    }
}
