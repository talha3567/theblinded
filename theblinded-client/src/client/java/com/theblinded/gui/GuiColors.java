package com.theblinded.gui;

import com.theblinded.TheBlindedClient;
import com.theblinded.config.GuiConfig;
import com.theblinded.module.Category;

/**
 * Shared color palette for TheBlinded GUI.
 */
public final class GuiColors {

    private GuiColors() {}

    public static int getCategoryAccent(Category category) {
        GuiConfig cfg = null;
        if (TheBlindedClient.getInstance() != null) cfg = TheBlindedClient.getInstance().getGuiConfig();
        if (cfg != null) {
            return switch (category) {
                case COMBAT -> cfg.combatAccent;
                case MOVEMENT -> cfg.movementAccent;
                case RENDER -> cfg.renderAccent;
                case PLAYER -> cfg.playerAccent;
                case WORLD -> cfg.worldAccent;
                case MISC -> cfg.miscAccent;
            };
        }
        return switch (category) {
            case COMBAT -> 0xFFFF4466;
            case MOVEMENT -> 0xFF44FF88;
            case RENDER -> 0xFF00D4FF;
            case PLAYER -> 0xFFFFAA44;
            case WORLD -> 0xFFAA66FF;
            case MISC -> 0xFFCCCCCC;
        };
    }

    public static int getCategoryDark(Category category) {
        return darken(getCategoryAccent(category), 0.6f);
    }

    public static int brighten(int color, int amount) {
        int a = (color >> 24) & 0xFF;
        int r = Math.min(255, ((color >> 16) & 0xFF) + amount);
        int g = Math.min(255, ((color >> 8) & 0xFF) + amount);
        int b = Math.min(255, (color & 0xFF) + amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int darken(int color, float factor) {
        int a = (color >> 24) & 0xFF;
        int r = (int) (((color >> 16) & 0xFF) * factor);
        int g = (int) (((color >> 8) & 0xFF) * factor);
        int b = (int) ((color & 0xFF) * factor);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int blend(int c1, int c2, float ratio) {
        int a = (int) (((c1 >> 24) & 0xFF) * (1 - ratio) + ((c2 >> 24) & 0xFF) * ratio);
        int r = (int) (((c1 >> 16) & 0xFF) * (1 - ratio) + ((c2 >> 16) & 0xFF) * ratio);
        int g = (int) (((c1 >> 8) & 0xFF) * (1 - ratio) + ((c2 >> 8) & 0xFF) * ratio);
        int b = (int) ((c1 & 0xFF) * (1 - ratio) + (c2 & 0xFF) * ratio);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int rgbOrArgb, int alpha0to255) {
        int rgb = rgbOrArgb & 0x00FFFFFF;
        int a = Math.max(0, Math.min(255, alpha0to255));
        return (a << 24) | rgb;
    }
}
