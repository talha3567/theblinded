package com.theblinded.mixin;

import com.theblinded.TheBlindedClient;
import com.theblinded.module.modules.movement.Step;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Handles Step — increases step height for the local player.
 */
@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "getStepHeight", at = @At("RETURN"), cancellable = true)
    private void onGetStepHeight(CallbackInfoReturnable<Float> cir) {
        if (TheBlindedClient.getInstance() == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        // Only apply to local player
        if (!((Object)this).equals(mc.player)) return;

        Step step = (Step) TheBlindedClient.getInstance().getModuleManager().getModuleByName("Step");
        if (step != null && step.isEnabled()) {
            cir.setReturnValue((float) step.getStepHeight());
        }
    }
}
