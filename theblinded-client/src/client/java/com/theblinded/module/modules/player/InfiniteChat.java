package com.theblinded.module.modules.player;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * InfiniteChat — removes the chat message length limit.
 * Adapted from Wurst's InfiniChatHack.
 * Actual bypass is in the mixin.
 */
public class InfiniteChat extends Module {

    public InfiniteChat() {
        super("InfiniteChat", "Removes the chat message length limit.", Category.PLAYER);
    }
}
