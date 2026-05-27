package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.joml.Matrix4f;

/**
 * Tracers — draws lines from the player to nearby entities.
 * Adapted from Meteor Client's Tracers.
 */
public class Tracers extends Module {

    public boolean players = true;
    public boolean mobs = true;

    public Tracers() {
        super("Tracers", "Draws lines to nearby entities.", Category.RENDER);
    }

    public void onRender(MatrixStack matrices, Camera camera) {
        if (mc.world == null || mc.player == null) return;

        var tessellator = Tessellator.getInstance();
        var buf = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f mat = matrices.peek().getPositionMatrix();

        double cx = -camera.getPos().x;
        double cy = -camera.getPos().y;
        double cz = -camera.getPos().z;

        // Origin: player eye position relative to camera
        float ox = (float)(mc.player.getX() + cx);
        float oy = (float)(mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()) + cy);
        float oz = (float)(mc.player.getZ() + cz);

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (living.isDead()) continue;

            boolean isPlayer = entity instanceof PlayerEntity;
            if (isPlayer && !players) continue;
            if (!isPlayer && !mobs) continue;

            float r = isPlayer ? 1f : 0f;
            float g = isPlayer ? 0f : 1f;

            float tx = (float)(entity.getX() + cx);
            float ty = (float)(entity.getY() + entity.getHeight() / 2.0 + cy);
            float tz = (float)(entity.getZ() + cz);

            buf.vertex(mat, ox, oy, oz).color(r, g, 0f, 1f);
            buf.vertex(mat, tx, ty, tz).color(r, g, 0f, 1f);
        }

        BufferRenderer.drawWithGlobalProgram(buf.end());
    }
}
