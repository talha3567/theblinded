package com.theblinded.module.modules.misc;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;

/**
 * BetterChat — enhances chat with colors and formatting.
 * Adapted from Meteor Client's BetterChat.
 */
public class BetterChat extends Module {

    private final BooleanSetting timestamps = new BooleanSetting("Timestamps", "Show timestamps in chat", true);
    private final BooleanSetting clearChat = new BooleanSetting("Anti Spam", "Reduce duplicate messages", true);
    private final BooleanSetting copyCoords = new BooleanSetting("Copy Coords", "Highlight coordinates in chat", true);
    private final BooleanSetting greenText = new BooleanSetting("Green Text", "Enable > green text", true);

    private String lastMessage = "";

    public BetterChat() {
        super("BetterChat", "Enhances chat with extra features.", Category.MISC);
        addSetting(timestamps);
        addSetting(clearChat);
        addSetting(copyCoords);
        addSetting(greenText);
    }

    public String formatMessage(String message) {
        if (!isEnabled()) return message;

        String result = message;

        if (timestamps.isEnabled()) {
            java.time.LocalTime now = java.time.LocalTime.now();
            result = "§8[" + String.format("%02d:%02d", now.getHour(), now.getMinute()) + "§8] " + result;
        }

        if (greenText.isEnabled() && message.startsWith(">")) {
            result = "§a" + message;
        }

        if (copyCoords.isEnabled()) {
            result = result.replaceAll(
                "(-?\\d+),\\s*(-?\\d+),\\s*(-?\\d+)",
                "§b$1, $2, $3§r"
            );
        }

        return result;
    }

    public boolean isDuplicate(String message) {
        if (!isEnabled() || !clearChat.isEnabled()) return false;
        if (message.equals(lastMessage)) return true;
        lastMessage = message;
        return false;
    }
}
