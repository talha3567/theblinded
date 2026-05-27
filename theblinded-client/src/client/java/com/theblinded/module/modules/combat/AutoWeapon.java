package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;

/**
 * AutoWeapon — switches to the best weapon when attacking.
 * Adapted from Meteor Client's AutoWeapon and Wurst's AutoSwordHack.
 */
public class AutoWeapon extends Module {

    private final BooleanSetting onlyPlayers = new BooleanSetting("Only Players", "Only switch for players", false);
    private final BooleanSetting switchBack = new BooleanSetting("Switch Back", "Return to previous slot", false);

    private int previousSlot = -1;
    private Entity lastTarget = null;

    public AutoWeapon() {
        super("AutoWeapon", "Automatically switches to the best weapon.", Category.COMBAT);
        addSetting(onlyPlayers);
        addSetting(switchBack);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        Entity target = findNearbyTarget();
        if (target != null) {
            if (previousSlot == -1) {
                previousSlot = mc.player.getInventory().selectedSlot;
            }
            int weaponSlot = findBestWeapon();
            if (weaponSlot != -1) {
                mc.player.getInventory().selectedSlot = weaponSlot;
            }
            lastTarget = target;
        } else if (switchBack.isEnabled() && previousSlot != -1 && lastTarget != null) {
            mc.player.getInventory().selectedSlot = previousSlot;
            previousSlot = -1;
            lastTarget = null;
        }
    }

    private Entity findNearbyTarget() {
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living) || living.isDead()) continue;
            if (onlyPlayers.isEnabled() && !(entity instanceof PlayerEntity)) continue;
            if (mc.player.distanceTo(entity) <= 6.0) return entity;
        }
        return null;
    }

    private int findBestWeapon() {
        int bestSlot = -1;
        float bestDamage = 0;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;

            float damage = getWeaponScore(stack);
            if (damage > bestDamage) {
                bestDamage = damage;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private float getWeaponScore(ItemStack stack) {
        var item = stack.getItem();
        String id = Registries.ITEM.getId(item).getPath();
        if (id.contains("sword")) return 10.0f;
        if (id.contains("axe")) return 9.0f;
        if (item == Items.TRIDENT) return 9.0f;
        if (id.contains("pickaxe")) return 5.0f;
        if (stack.isDamageable()) return 2.0f;
        return 1.0f;
    }

    @Override
    public void onDisable() {
        if (switchBack.isEnabled() && previousSlot != -1 && mc.player != null) {
            mc.player.getInventory().selectedSlot = previousSlot;
        }
        previousSlot = -1;
        lastTarget = null;
    }
}
