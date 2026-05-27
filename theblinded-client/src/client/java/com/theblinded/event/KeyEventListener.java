package com.theblinded.event;

import com.theblinded.TheBlindedClient;
import com.theblinded.gui.ClickGui;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/**
 * Listens for key events using Fabric's event system.
 * This is more reliable than mixin-based key detection.
 */
public class KeyEventListener {

    private static boolean shiftWasPressed = false;
    private static long lastToggleTime = 0;
    private static final long TOGGLE_COOLDOWN = 200; // 200ms cooldown to prevent rapid toggling

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;

            long window = client.getWindow().getHandle();
            
            // Check Right Shift (key 344)
            boolean rightShiftPressed = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            
            // Check Left Shift (key 340) as fallback
            boolean leftShiftPressed = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS;
            
            boolean shiftNowPressed = rightShiftPressed || leftShiftPressed;
            
            // Detect key press (transition from not pressed to pressed)
            // Only toggle if enough time has passed since last toggle
            if (shiftNowPressed && !shiftWasPressed) {
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastToggleTime >= TOGGLE_COOLDOWN) {
                    handleShiftPress(client);
                    lastToggleTime = currentTime;
                }
            }
            
            shiftWasPressed = shiftNowPressed;
        });
    }

    private static void handleShiftPress(MinecraftClient client) {
        TheBlindedClient theBlinded = TheBlindedClient.getInstance();
        if (theBlinded == null) return;

        if (client.currentScreen == null) {
            // Open GUI
            client.setScreen(theBlinded.getClickGui());
            TheBlindedClient.LOGGER.info("ClickGUI opened");
        } else if (client.currentScreen instanceof ClickGui) {
            // Close GUI
            client.setScreen(null);
            TheBlindedClient.LOGGER.info("ClickGUI closed");
        }
    }
}
