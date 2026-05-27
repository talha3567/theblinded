package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/**
 * AutoFish — automatically catches fish.
 * Adapted from Meteor Client's AutoFish and Wurst's AutoFishHack.
 */
public class AutoFish extends Module {

    private final DoubleSetting recastDelay = new DoubleSetting("Recast Delay", "Ticks before recasting", 20.0, 5.0, 60.0);
    private final BooleanSetting autoRecast = new BooleanSetting("Auto Recast", "Automatically recast rod", true);

    private int delayTimer = 0;
    private boolean waitingToRecast = false;

    public AutoFish() {
        super("AutoFish", "Automatically catches fish.", Category.PLAYER);
        addSetting(recastDelay);
        addSetting(autoRecast);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (!mc.player.getMainHandStack().isOf(Items.FISHING_ROD)
                && !mc.player.getOffHandStack().isOf(Items.FISHING_ROD)) return;

        if (waitingToRecast) {
            delayTimer++;
            if (delayTimer >= recastDelay.getValue()) {
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                waitingToRecast = false;
                delayTimer = 0;
            }
            return;
        }

        FishingBobberEntity bobber = mc.player.fishHook;
        if (bobber == null) {
            if (autoRecast.isEnabled()) {
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            }
            return;
        }

        if (bobber.getHookedEntity() != null || isBobberBiting(bobber)) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            waitingToRecast = autoRecast.isEnabled();
            delayTimer = 0;
        }
    }

    private boolean isBobberBiting(FishingBobberEntity bobber) {
        return bobber.getVelocity().y < -0.05;
    }

    @Override
    public void onDisable() {
        delayTimer = 0;
        waitingToRecast = false;
    }
}
