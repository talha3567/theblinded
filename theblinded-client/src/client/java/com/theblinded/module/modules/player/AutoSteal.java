package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

/**
 * AutoSteal — automatically moves items from a container to your inventory.
 */
public class AutoSteal extends Module {

    private final DoubleSetting delay = new DoubleSetting("Delay", "Delay between items (ticks)", 1.0, 0.0, 10.0);
    private final BooleanSetting autoClose = new BooleanSetting("Auto Close", "Close after stealing everything", true);
    private int timer = 0;

    public AutoSteal() {
        super("AutoSteal", "Automatically steals items from containers.", Category.PLAYER);
        addSetting(delay);
        addSetting(autoClose);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (!(mc.player.currentScreenHandler instanceof GenericContainerScreenHandler handler)) return;

        if (timer > 0) {
            timer--;
            return;
        }

        boolean empty = true;
        int containerSize = handler.getInventory().size();
        for (int i = 0; i < containerSize; i++) {
            if (!handler.getInventory().getStack(i).isEmpty()) {
                mc.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                timer = delay.getValue().intValue();
                empty = false;
                break;
            }
        }

        if (empty && autoClose.isEnabled()) {
            mc.player.closeHandledScreen();
        }
    }
}
