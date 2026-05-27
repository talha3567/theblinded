package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

/**
 * Nametags — renders name tags above entities with health info.
 * Adapted from Meteor Client's Nametags and Wurst's NameTagsHack.
 */
public class Nametags extends Module {

    public boolean showHealth = true;
    public boolean showDistance = true;

    public Nametags() {
        super("Nametags", "Shows name tags with health above entities.", Category.RENDER);
    }

    public void onRender(MatrixStack matrices, VertexConsumerProvider.Immediate immediate, Camera camera) {
        if (mc.world == null || mc.player == null) return;

        TextRenderer tr = mc.textRenderer;

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (living.isDead()) continue;

            double dx = entity.getX() - camera.getPos().x;
            double dy = entity.getY() + entity.getHeight() + 0.5 - camera.getPos().y;
            double dz = entity.getZ() - camera.getPos().z;

            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist > 64) continue;

            String name = entity.getName().getString();
            if (showHealth && entity instanceof LivingEntity le) {
                name += " §c" + (int) le.getHealth() + "§7/§c" + (int) le.getMaxHealth();
            }
            if (showDistance) {
                name += " §7[" + (int) dist + "m]";
            }

            matrices.push();
            matrices.translate(dx, dy, dz);
            matrices.multiply(camera.getRotation());
            float scale = 0.025f;
            matrices.scale(-scale, -scale, scale);

            Matrix4f mat = matrices.peek().getPositionMatrix();
            float w = tr.getWidth(name) / 2f;
            tr.draw(name, -w, 0, 0xFFFFFF, false, mat, immediate,
                    TextRenderer.TextLayerType.SEE_THROUGH, 0x44000000, 0xF000F0);

            matrices.pop();
        }
    }
}
