package com.theblinded.module.modules.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * ESP — draws colored boxes and tracers around entities.
 * Enhanced with Meteor Client features.
 */
public class ESP extends Module {

    private final BooleanSetting showPlayers = new BooleanSetting("Players", "Show players", true);
    private final BooleanSetting showMobs = new BooleanSetting("Mobs", "Show mobs", true);
    private final BooleanSetting tracers = new BooleanSetting("Tracers", "Draw lines to entities", false);
    private final DoubleSetting boxAlpha = new DoubleSetting("Box Alpha", "Transparency of boxes", 0.3, 0.0, 1.0);

    public ESP() {
        super("ESP", "Draws boxes around entities through walls.", Category.RENDER);
        addSetting(showPlayers);
        addSetting(showMobs);
        addSetting(tracers);
        addSetting(boxAlpha);
    }

    /**
     * Called from the GameRenderer mixin after world render.
     */
    public void onRender(MatrixStack matrices, Camera camera) {
        if (!isEnabled()) return;
        if (mc.world == null || mc.player == null) return;

        float alpha = boxAlpha.getValue().floatValue();
        var tessellator = Tessellator.getInstance();

        // Render Boxes
        var buf = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (living.isDead()) continue;

            boolean isPlayer = entity instanceof PlayerEntity;
            if (isPlayer && !showPlayers.isEnabled()) continue;
            if (!isPlayer && !showMobs.isEnabled()) continue;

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

        // Render Tracers
        if (tracers.isEnabled()) {
            RenderSystem.disableDepthTest();
            var tracerBuf = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            Vec3d start = new Vec3d(0, 0, 1)
                .rotateX(-(float) Math.toRadians(mc.player.getPitch()))
                .rotateY(-(float) Math.toRadians(mc.player.getYaw()));

            for (Entity entity : mc.world.getEntities()) {
                if (entity == mc.player) continue;
                if (!(entity instanceof LivingEntity living)) continue;
                if (living.isDead()) continue;

                boolean isPlayer = entity instanceof PlayerEntity;
                if (isPlayer && !showPlayers.isEnabled()) continue;
                if (!isPlayer && !showMobs.isEnabled()) continue;

                float r = isPlayer ? 1f : 0f;
                float g = isPlayer ? 0f : 1f;
                float b = 0f;

                Vec3d end = entity.getPos().add(0, entity.getHeight() / 2, 0).subtract(camera.getPos());

                Matrix4f mat = matrices.peek().getPositionMatrix();
                tracerBuf.vertex(mat, (float)start.x, (float)start.y, (float)start.z).color(r, g, b, 1f);
                tracerBuf.vertex(mat, (float)end.x, (float)end.y, (float)end.z).color(r, g, b, 1f);
            }
            BufferRenderer.drawWithGlobalProgram(tracerBuf.end());
            RenderSystem.enableDepthTest();
        }
    }

    private void drawBox(MatrixStack matrices, VertexConsumer buf, Box box, float r, float g, float b, float a) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ;
        float x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;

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
