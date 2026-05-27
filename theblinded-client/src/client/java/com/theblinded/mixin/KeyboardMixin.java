package com.theblinded.mixin;

import com.theblinded.TheBlindedClient;
import com.theblinded.gui.ClickGui;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts key presses to:
 *  - Open the ClickGUI on Right Shift
 *  - Forward key presses to the ModuleManager for keybinds
 */
@Mixin(Keyboard.class)
public class KeyboardMixin {

    @Shadow @Final private MinecraftClient client;

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        // Only process key press events
        if (action != GLFW.GLFW_PRESS) return;
        
        TheBlindedClient theBlinded = TheBlindedClient.getInstance();
        if (theBlinded == null) return;

        // Right Shift = GLFW key 344 (0x158)
        // Also check for Left Shift (340) as fallback
        if (key == 344 || key == 340) {
            // Check if we're holding Shift alone (no other modifiers)
            boolean isShiftOnly = (modifiers & GLFW.GLFW_MOD_CONTROL) == 0 
                                && (modifiers & GLFW.GLFW_MOD_ALT) == 0;
            
            if (isShiftOnly) {
                if (client.currentScreen == null) {
                    // Open GUI
                    client.execute(() -> client.setScreen(theBlinded.getClickGui()));
                    ci.cancel();
                    return;
                } else if (client.currentScreen instanceof ClickGui) {
                    // Close GUI
                    client.setScreen(null);
                    ci.cancel();
                    return;
                }
            }
        }

        // Forward to module manager for keybind toggles (only when no screen is open)
        if (client.currentScreen == null) {
            theBlinded.getModuleManager().onKeyPress(key);
        }
    }
}
