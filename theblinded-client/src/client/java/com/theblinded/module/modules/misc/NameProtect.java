package com.theblinded.module.modules.misc;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * NameProtect — replaces your username in chat with a fake name.
 * Adapted from Wurst's NameProtectHack.
 */
public class NameProtect extends Module {

    public String fakeName = "Player";

    public NameProtect() {
        super("NameProtect", "Hides your real username in chat.", Category.MISC);
    }

    public String protect(String text) {
        if (!isEnabled() || mc.player == null) return text;
        return text.replace(mc.player.getName().getString(), fakeName);
    }
}
