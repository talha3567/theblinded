package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;

/**
 * NoRender — disables various visual effects.
 * Adapted from Meteor Client's NoRender.
 */
public class NoRender extends Module {

    private final BooleanSetting noHurtCam = new BooleanSetting("No Hurt Cam", "Disable hurt camera shake", true);
    private final BooleanSetting noFire = new BooleanSetting("No Fire Overlay", "Disable fire overlay", true);
    private final BooleanSetting noPumpkin = new BooleanSetting("No Pumpkin", "Disable pumpkin blur", true);
    private final BooleanSetting noPortal = new BooleanSetting("No Portal", "Disable portal overlay", true);
    private final BooleanSetting noWeather = new BooleanSetting("No Weather", "Disable rain/snow", false);
    private final BooleanSetting noBossBar = new BooleanSetting("No Boss Bar", "Hide boss bars", false);

    public NoRender() {
        super("NoRender", "Disables various visual effects.", Category.RENDER);
        addSetting(noHurtCam);
        addSetting(noFire);
        addSetting(noPumpkin);
        addSetting(noPortal);
        addSetting(noWeather);
        addSetting(noBossBar);
    }

    public boolean shouldHideHurtCam() { return isEnabled() && noHurtCam.isEnabled(); }
    public boolean shouldHideFire() { return isEnabled() && noFire.isEnabled(); }
    public boolean shouldHidePumpkin() { return isEnabled() && noPumpkin.isEnabled(); }
    public boolean shouldHidePortal() { return isEnabled() && noPortal.isEnabled(); }
    public boolean shouldHideWeather() { return isEnabled() && noWeather.isEnabled(); }
    public boolean shouldHideBossBar() { return isEnabled() && noBossBar.isEnabled(); }
}
