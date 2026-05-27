package com.theblinded.module.modules.misc;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * FancyChat — adds Unicode formatting to chat messages.
 * Adapted from Wurst's FancyChatHack.
 */
public class FancyChat extends Module {

    public boolean bold = false;
    public boolean italic = true;

    public FancyChat() {
        super("FancyChat", "Adds fancy formatting to your chat messages.", Category.MISC);
    }

    public String format(String message) {
        if (!isEnabled()) return message;
        StringBuilder sb = new StringBuilder();
        for (char c : message.toCharArray()) {
            if (italic && c >= 'a' && c <= 'z') {
                // Map to Mathematical Italic Small Letters (U+1D44E)
                sb.appendCodePoint(0x1D44E + (c - 'a'));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
