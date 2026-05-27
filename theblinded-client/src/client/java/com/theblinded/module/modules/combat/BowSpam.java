package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/**
 * BowSpam — rapidly fires bow shots.
 * Adapted from Meteor Client's BowSpam.
 */
public class BowSpam extends Module {

    private final DoubleSetting charge = new DoubleSetting("Charge", "Bow charge ticks (3=full)", 3.0, 1.0, 20.0);
    private final BooleanSetting onlyOnGround = new BooleanSetting("Only On Ground", "Only shoot when on ground", false);

    private int chargeTimer = 0;
    private boolean charging = false;

    public BowSpam() {
        super("BowSpam", "Rapidly fires bow shots.", Category.COMBAT);
        addSetting(charge);
        addSetting(onlyOnGround);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (!mc.player.getMainHandStack().isOf(Items.BOW)) return;
        if (onlyOnGround.isEnabled() && !mc.player.isOnGround()) return;

        if (!charging) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            charging = true;
            chargeTimer = 0;
        }

        chargeTimer++;
        if (chargeTimer >= charge.getValue()) {
            mc.interactionManager.stopUsingItem(mc.player);
            mc.player.swingHand(Hand.MAIN_HAND);
            charging = false;
            chargeTimer = 0;
        }
    }

    @Override
    public void onDisable() {
        if (charging && mc.player != null && mc.interactionManager != null) {
            mc.interactionManager.stopUsingItem(mc.player);
        }
        charging = false;
        chargeTimer = 0;
    }
}
