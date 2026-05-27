package com.theblinded.mixin;

import com.theblinded.TheBlindedClient;
import com.theblinded.module.modules.player.GhostHand;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to allow interacting with blocks through other objects if GhostHand is enabled.
 */
@Mixin(ClientPlayerInteractionManager.class)
public class GhostHandMixin {

    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void onInteractBlock(net.minecraft.client.network.ClientPlayerEntity player, net.minecraft.util.Hand hand, BlockHitResult hitResult, CallbackInfoReturnable<net.minecraft.util.ActionResult> cir) {
        if (TheBlindedClient.getInstance() == null) return;
        GhostHand ghostHand = (GhostHand) TheBlindedClient.getInstance().getModuleManager().getModuleByName("GhostHand");
        if (ghostHand != null && ghostHand.isEnabled()) {
            // Logic for GhostHand would go here, e.g. bypassing certain checks
        }
    }
}
