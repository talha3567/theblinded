package com.theblinded.module.modules.movement;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.EnumSetting;

/**
 * AutoWalk — automatically walks forward.
 * Adapted from Meteor Client's AutoWalk and Wurst's AutoWalkHack.
 */
public class AutoWalk extends Module {

    public enum Direction {
        FORWARD("Forward"),
        BACKWARD("Backward"),
        LEFT("Left"),
        RIGHT("Right");

        public final String displayName;
        Direction(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }

    private final EnumSetting<Direction> direction = new EnumSetting<>("Direction", "Walk direction", Direction.FORWARD);
    private final BooleanSetting sprint = new BooleanSetting("Sprint", "Sprint while walking", false);

    public AutoWalk() {
        super("AutoWalk", "Automatically walks in a direction.", Category.MOVEMENT);
        addSetting(direction);
        addSetting(sprint);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        mc.player.input.movementForward = switch (direction.getValue()) {
            case FORWARD -> 1.0f;
            case BACKWARD -> -1.0f;
            default -> 0.0f;
        };
        mc.player.input.movementSideways = switch (direction.getValue()) {
            case LEFT -> 1.0f;
            case RIGHT -> -1.0f;
            default -> 0.0f;
        };

        if (sprint.isEnabled()) {
            mc.player.setSprinting(true);
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.input.movementForward = 0;
            mc.player.input.movementSideways = 0;
        }
    }
}
