package com.theblinded.module.modules.render;

import com.theblinded.module.Category;
import com.theblinded.module.Module;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;

/**
 * ESP — draws colored boxes around entities.
 * Adapted from Meteor Client's ESP and Wurst's PlayerEspHack/MobEspHack.
 */
public class ESP extends Module {

    public boolean players = true;
    public boolean mobs = true;
    public boolean animals = false;
    public float red = 1f, green = 0f, blue = 0f, alpha = 0.3f;

    public ESP() {
        super("ESP", "Draws boxes around entities through walls.", Category.RENDER);
    }

    /**
     * Called from the GameRenderer mixin after world render.
     */
    public void onRender(MatrixStack matrices, Camera camera) {
        if (mc.world == null || mc.player == null) return;

        var tessellator = Tessellator.getInstance();
        var buf = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (living.isDead()) continue;

            boolean isPlayer = entity instanceof PlayerEntity;
            if (isPlayer && !players) continue;
            if (!isPlayer && !mobs) continue;

            float r = isPlayer ? 1f : 0f;
            float g = isPlayer ? 0f : 1f;
            float b = 0f;

            Box box = entity.getBoundingBox().offset(
                -camera.getPos().x,
                -camera.getPos().y,
                -camera.getPos().z
            );

            drawBox(matrices, buf, box, r, g, b, alpha);
        }

        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private void drawBox(MatrixStack matrices, VertexConsumer buf, Box box, float r, float g, float b, float a) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ;
        float x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;

        // 6 faces of the box
        // Bottom
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y1, z2).color(r, g, b, a);
        // Top
        buf.vertex(mat, x1, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z1).color(r, g, b, a);
        // North
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z1).color(r, g, b, a);
        // South
        buf.vertex(mat, x1, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z2).color(r, g, b, a);
        // West
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x1, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z1).color(r, g, b, a);
        // East
        buf.vertex(mat, x2, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z2).color(r, g, b, a);
    }
}
