package com.theblinded.gui;

import com.theblinded.TheBlindedClient;
import com.theblinded.friends.FriendManager;
import com.theblinded.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.Comparator;
import java.util.List;

/**
 * Renders the active module list and watermark on the HUD.
 */
public class HudRenderer implements HudRenderCallback {

    @Override
    public void onHudRender(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        if (TheBlindedClient.getInstance() == null) return;
        if (mc.currentScreen instanceof ClickGui) return;

        renderWatermark(ctx, mc);
        renderArrayList(ctx, mc);
    }

    private void renderWatermark(DrawContext ctx, MinecraftClient mc) {
        String text = "TheBlinded";
        String version = "v1.0";
        int x = 4;
        int y = 4;

        ctx.fill(x, y, x + mc.textRenderer.getWidth(text) + mc.textRenderer.getWidth(version) + 14, y + 12, 0x99000000);
        ctx.fill(x, y, x + 2, y + 12, 0xFF00D4FF);
        ctx.drawTextWithShadow(mc.textRenderer, "§b§l" + text + " §7" + version, x + 5, y + 2, 0xFFFFFF);
    }

    private void renderArrayList(DrawContext ctx, MinecraftClient mc) {
        var cfg = TheBlindedClient.getInstance().getGuiConfig();
        List<Module> active = TheBlindedClient.getInstance().getModuleManager().getModules()
                .stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt(m -> -mc.textRenderer.getWidth(m.name)))
                .toList();

        if (active.isEmpty()) return;

        int screenWidth = ctx.getScaledWindowWidth();
        int y = 4;

        for (Module mod : active) {
            int accent = GuiColors.getCategoryAccent(mod.category);
            int w = mc.textRenderer.getWidth(mod.name);
            int x = screenWidth - w - 6;

            int bgAlpha = Math.max(0, Math.min(200, cfg.panelAlpha));
            ctx.fill(x - 3, y - 1, screenWidth - 2, y + 10, (bgAlpha << 24));
            ctx.fill(x - 3, y - 1, x - 1, y + 10, accent);
            ctx.drawTextWithShadow(mc.textRenderer, mod.name, x, y, accent);

            y += 12;
        }
    }
}
