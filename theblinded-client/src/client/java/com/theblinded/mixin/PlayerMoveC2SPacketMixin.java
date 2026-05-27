package com.theblinded.mixin;

import com.theblinded.TheBlindedClient;
import com.theblinded.module.modules.movement.NoFall;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Handles NoFall (forces onGround=true).
 * Note: Constructor injection disabled due to signature mismatch in 1.21.4
 */
@Mixin(PlayerMoveC2SPacket.class)
public abstract class PlayerMoveC2SPacketMixin {

    @Shadow protected boolean onGround;
}
