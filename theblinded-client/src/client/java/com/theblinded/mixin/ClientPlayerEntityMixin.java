package com.theblinded.mixin;

import com.theblinded.TheBlindedClient;
import com.theblinded.module.modules.movement.SafeWalk;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Handles SafeWalk (sneak on edges).
 */
@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {

    /**
     * SafeWalk — makes the player sneak when near an edge.
     */
    @Inject(method = "isAutoJumpEnabled", at = @At("HEAD"), cancellable = true)
    private void onIsAutoJumpEnabled(CallbackInfoReturnable<Boolean> cir) {
        if (TheBlindedClient.getInstance() == null) return;
        SafeWalk sw = (SafeWalk) TheBlindedClient.getInstance().getModuleManager().getModuleByName("SafeWalk");
        if (sw != null && sw.isEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
