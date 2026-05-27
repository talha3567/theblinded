package com.theblinded.module.modules.misc;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

/**
 * AutoSign — automatically writes text on signs.
 * Adapted from Wurst's AutoSignHack.
 */
public class AutoSign extends Module {

    public String line1 = "TheBlinded";
    public String line2 = "";
    public String line3 = "";
    public String line4 = "";

    public AutoSign() {
        super("AutoSign", "Automatically writes text on signs.", Category.MISC);
    }
}
