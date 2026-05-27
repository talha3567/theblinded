package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;

/**
 * Zoom — zooms your view by reducing FOV.
 * Adapted from Meteor Client's Zoom and Wurst's ZoomOtf.
 */
public class Zoom extends Module {

    private final DoubleSetting level = new DoubleSetting("Zoom Level", "FOV divisor (higher = more zoom)", 4.0, 1.0, 20.0);
    private final BooleanSetting smooth = new BooleanSetting("Smooth", "Smooth zoom transition", true);
    private final BooleanSetting scrollAdjust = new BooleanSetting("Scroll Adjust", "Adjust zoom with scroll wheel", true);

    private int originalFov = 70;
    private double currentZoom = 1.0;
    private double targetZoom = 1.0;

    public Zoom() {
        super("Zoom", "Zooms your view.", Category.RENDER);
        addSetting(level);
        addSetting(smooth);
        addSetting(scrollAdjust);
    }

    @Override
    public void onEnable() {
        if (mc.options != null) {
            originalFov = mc.options.getFov().getValue();
        }
        targetZoom = level.getValue();
        currentZoom = smooth.isEnabled() ? 1.0 : targetZoom;
    }

    @Override
    public void onDisable() {
        if (mc.options != null) {
            mc.options.getFov().setValue(originalFov);
        }
        currentZoom = 1.0;
        targetZoom = 1.0;
    }

    @Override
    public void onTick() {
        if (mc.options == null) return;

        if (smooth.isEnabled()) {
            currentZoom += (targetZoom - currentZoom) * 0.15;
        } else {
            currentZoom = targetZoom;
        }

        double zoomedFov = originalFov / currentZoom;
        mc.options.getFov().setValue(Math.max(10, (int) zoomedFov));
    }

    public void adjustZoom(double delta) {
        if (!scrollAdjust.isEnabled() || !isEnabled()) return;
        targetZoom = Math.max(1.0, Math.min(20.0, targetZoom + delta));
    }

    public double getTargetZoom() {
        return targetZoom;
    }
}
