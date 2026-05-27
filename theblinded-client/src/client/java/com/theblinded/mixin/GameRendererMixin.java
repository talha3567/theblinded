package com.theblinded.mixin;

import com.theblinded.TheBlindedClient;
import com.theblinded.module.modules.render.*;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Hooks into the render pipeline for ESP, Tracers, StorageESP, NoFog.
 * Note: Render hooks disabled due to method signature complexity in 1.21.4
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // Render hooks will be implemented via event system instead
}
