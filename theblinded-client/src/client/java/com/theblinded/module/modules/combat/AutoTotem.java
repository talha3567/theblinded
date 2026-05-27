package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/**
 * AutoTotem — keeps a Totem of Undying in the offhand.
 * Enhanced with Meteor Client's smart mode with multiple damage type detection.
 */
public class AutoTotem extends Module {

    // Mode Settings
    private final EnumSetting<TotemMode> mode = new EnumSetting<>("Mode", "Totem swap mode", TotemMode.SMART);
    
    // Health Settings
    private final DoubleSetting healthThreshold = new DoubleSetting("Health Threshold", "Health to swap totem", 10.0, 0.5, 20.0);
    
    // Damage Detection Settings
    private final BooleanSetting checkFall = new BooleanSetting("Check Fall", "Detect fall damage", true);
    private final BooleanSetting checkExplosion = new BooleanSetting("Check Explosion", "Detect explosion damage", true);
    private final BooleanSetting checkElytra = new BooleanSetting("Check Elytra", "Detect elytra damage", true);
    private final BooleanSetting checkFire = new BooleanSetting("Check Fire", "Detect fire damage", true);
    
    // Timing Settings
    private final DoubleSetting swapDelay = new DoubleSetting("Swap Delay", "Ticks between swaps", 0.0, 0.0, 10.0);
    
    private int swapTimer = 0;

    public enum TotemMode {
        SMART("Smart"),
        STRICT("Strict"),
        ALWAYS("Always");
        
        public final String displayName;
        TotemMode(String displayName) {
            this.displayName = displayName;
        }
    }

    public AutoTotem() {
        super("AutoTotem", "Automatically keeps a totem in your offhand with smart detection.", Category.COMBAT);
        addSetting(mode);
        addSetting(healthThreshold);
        addSetting(checkFall);
        addSetting(checkExplosion);
        addSetting(checkElytra);
        addSetting(checkFire);
        addSetting(swapDelay);
    }

    @Override
    public void onEnable() {
        swapTimer = 0;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;

        swapTimer++;
        if (swapTimer < swapDelay.getValue()) return;

        var offhand = mc.player.getOffHandStack();
        if (offhand.getItem() == Items.TOTEM_OF_UNDYING) {
            // Already have totem, check if we should keep it
            if (shouldKeepTotem()) return;
        }

        // Find totem in inventory (slots 0-35)
        var inv = mc.player.getInventory();
        for (int i = 0; i < 36; i++) {
            var stack = inv.getStack(i);
            if (stack.getItem() != Items.TOTEM_OF_UNDYING) continue;

            // Move totem to offhand via screen handler
            if (mc.player.currentScreenHandler != null) {
                // Slot 45 is offhand in player inventory screen
                mc.interactionManager.clickSlot(
                        mc.player.currentScreenHandler.syncId,
                        i,
                        0,
                        SlotActionType.PICKUP,
                        mc.player
                );
                mc.interactionManager.clickSlot(
                        mc.player.currentScreenHandler.syncId,
                        45,
                        0,
                        SlotActionType.PICKUP,
                        mc.player
                );
                swapTimer = 0;
            }
            return;
        }
    }

    private boolean shouldKeepTotem() {
        return switch (mode.getValue()) {
            case ALWAYS -> true;
            case STRICT -> mc.player.getHealth() <= healthThreshold.getValue();
            case SMART -> {
                // Check various damage conditions
                if (mc.player.getHealth() <= healthThreshold.getValue()) yield true;
                if (checkFall.isEnabled() && mc.player.fallDistance > 3) yield true;
                if (checkFire.isEnabled() && mc.player.isOnFire()) yield true;
                
                // Check for nearby explosions (simple check)
                if (checkExplosion.isEnabled()) {
                    for (var entity : mc.world.getEntities()) {
                        if (entity.getClass().getSimpleName().contains("Creeper")) {
                            if (mc.player.distanceTo(entity) < 10) yield true;
                        }
                    }
                }
                
                yield false;
            }
        };
    }
}

