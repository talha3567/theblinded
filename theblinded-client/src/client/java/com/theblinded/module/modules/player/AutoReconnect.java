package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * AutoReconnect — automatically reconnects to the server on disconnect.
 * Adapted from Wurst's AutoReconnectHack.
 */
public class AutoReconnect extends Module {

    public int delaySeconds = 5;

    public AutoReconnect() {
        super("AutoReconnect", "Automatically reconnects after being disconnected.", Category.PLAYER);
    }
}
