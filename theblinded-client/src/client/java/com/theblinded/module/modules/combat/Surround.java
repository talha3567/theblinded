package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Surround — automatically places obsidian around the player's feet.
 * Essential for CPVP to prevent anchor/crystal damage.
 */
public class Surround extends Module {

    private final BooleanSetting autoDisable = new BooleanSetting("Auto Disable", "Disables after placing", true);
    private final BooleanSetting onlyOnGround = new BooleanSetting("Only On Ground", "Only works when on ground", true);

    public Surround() {
        super("Surround", "Surrounds your feet with obsidian.", Category.COMBAT);
        addSetting(autoDisable);
        addSetting(onlyOnGround);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (onlyOnGround.isEnabled() && !mc.player.isOnGround()) return;

        BlockPos playerPos = mc.player.getBlockPos();
        BlockPos[] surroundPos = {
            playerPos.north(),
            playerPos.south(),
            playerPos.east(),
            playerPos.west()
        };

        int obiSlot = findObsidian();
        if (obiSlot == -1) return;

        int oldSlot = mc.player.getInventory().selectedSlot;
        boolean placed = false;

        for (BlockPos pos : surroundPos) {
            if (mc.world.getBlockState(pos).isReplaceable()) {
                // Switch
                mc.player.getInventory().selectedSlot = obiSlot;
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(obiSlot));

                // Place
                placeBlock(pos);
                placed = true;
            }
        }

        if (placed) {
            // Switch back
            mc.player.getInventory().selectedSlot = oldSlot;
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));

            if (autoDisable.isEnabled()) {
                toggle();
            }
        }
    }

    private void placeBlock(BlockPos pos) {
        Vec3d vec = Vec3d.ofCenter(pos);
        BlockHitResult bhr = new BlockHitResult(vec, Direction.UP, pos.down(), false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, bhr);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private int findObsidian() {
        for (int i = 0; i < 9; i++) {
            var stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.OBSIDIAN) || stack.isOf(Items.CRYING_OBSIDIAN)) return i;
        }
        return -1;
    }
}
