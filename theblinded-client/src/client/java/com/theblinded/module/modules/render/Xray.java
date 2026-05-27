package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.block.*;

import java.util.Set;

/**
 * Xray — makes non-ore blocks invisible.
 * Adapted from Meteor Client's Xray and Wurst's XRayHack.
 * Block visibility is checked in the mixin.
 */
public class Xray extends Module {

    /** Blocks that remain visible when Xray is active. */
    public static final Set<Block> VISIBLE_BLOCKS = Set.of(
        Blocks.DIAMOND_ORE,
        Blocks.DEEPSLATE_DIAMOND_ORE,
        Blocks.EMERALD_ORE,
        Blocks.DEEPSLATE_EMERALD_ORE,
        Blocks.GOLD_ORE,
        Blocks.DEEPSLATE_GOLD_ORE,
        Blocks.IRON_ORE,
        Blocks.DEEPSLATE_IRON_ORE,
        Blocks.COAL_ORE,
        Blocks.DEEPSLATE_COAL_ORE,
        Blocks.LAPIS_ORE,
        Blocks.DEEPSLATE_LAPIS_ORE,
        Blocks.REDSTONE_ORE,
        Blocks.DEEPSLATE_REDSTONE_ORE,
        Blocks.COPPER_ORE,
        Blocks.DEEPSLATE_COPPER_ORE,
        Blocks.NETHER_GOLD_ORE,
        Blocks.NETHER_QUARTZ_ORE,
        Blocks.ANCIENT_DEBRIS,
        Blocks.CHEST,
        Blocks.TRAPPED_CHEST,
        Blocks.ENDER_CHEST,
        Blocks.SPAWNER
    );

    public Xray() {
        super("Xray", "Makes non-ore blocks invisible.", Category.RENDER);
    }

    @Override
    public void onEnable() {
        if (mc.worldRenderer != null) mc.worldRenderer.reload();
    }

    @Override
    public void onDisable() {
        if (mc.worldRenderer != null) mc.worldRenderer.reload();
    }

    public boolean isVisible(Block block) {
        return VISIBLE_BLOCKS.contains(block);
    }
}
