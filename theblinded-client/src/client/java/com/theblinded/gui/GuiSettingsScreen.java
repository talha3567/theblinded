package com.theblinded.gui;

import com.theblinded.TheBlindedClient;
import com.theblinded.config.GuiConfig;
import com.theblinded.module.Category;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class GuiSettingsScreen extends Screen {
    private final Screen parent;
    private final GuiConfig cfg;

    private Category selectedCategory = Category.RENDER;

    public GuiSettingsScreen(Screen parent) {
        super(Text.literal("GUI Settings"));
        this.parent = parent;
        this.cfg = TheBlindedClient.getInstance().getGuiConfig();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(0, 0, this.width, this.height, 0x88000000);

        int w = Math.min(420, this.width - 40);
        int h = Math.min(260, this.height - 40);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        ctx.fill(x, y, x + w, y + h, 0xEE0D0D0D);
        ctx.fillGradient(x + 1, y + 1, x + w - 1, y + 26, 0xFF1A1A2E, 0xFF12122A);
        ctx.fill(x + 1, y + 25, x + w - 1, y + 27, 0xFF00D4FF);

        ctx.drawTextWithShadow(textRenderer, "§b§lGUI Settings", x + 10, y + 8, 0xFFFFFF);

        int rowY = y + 36;
        rowY = slider(ctx, x + 10, rowY, w - 20, "UI Scale", cfg.uiScale, 0.75, 1.5, mouseX, mouseY);
        rowY = slider(ctx, x + 10, rowY, w - 20, "Overlay Alpha", cfg.overlayAlpha, 0, 120, mouseX, mouseY);
        rowY = slider(ctx, x + 10, rowY, w - 20, "Panel Alpha", cfg.panelAlpha, 120, 255, mouseX, mouseY);

        ctx.drawTextWithShadow(textRenderer, "§7Accent category", x + 10, rowY + 2, 0x888888);
        drawCategoryRow(ctx, x + 150, rowY, w - 160, mouseX, mouseY);
        rowY += 20;

        int accent = GuiColors.getCategoryAccent(selectedCategory);
        int r = (accent >> 16) & 0xFF;
        int g = (accent >> 8) & 0xFF;
        int b = accent & 0xFF;

        int rr = (int) slider(ctx, x + 10, rowY, w - 20, "Accent R", r, 0, 255, mouseX, mouseY);
        rowY += 0; // slider already advanced inside
        int gg = (int) slider(ctx, x + 10, rowY, w - 20, "Accent G", g, 0, 255, mouseX, mouseY);
        int bb = (int) slider(ctx, x + 10, rowY, w - 20, "Accent B", b, 0, 255, mouseX, mouseY);

        int newAccent = 0xFF000000 | ((rr & 0xFF) << 16) | ((gg & 0xFF) << 8) | (bb & 0xFF);
        setAccent(selectedCategory, newAccent);

        int btnY = y + h - 28;
        drawButton(ctx, x + 10, btnY, 80, 18, "Save", 0xFF44FF88);
        drawButton(ctx, x + w - 90, btnY, 80, 18, "Back", 0xFF00D4FF);
        ctx.drawTextWithShadow(textRenderer, "§7Tip: drag sliders • Save writes to config/theblinded/gui.json", x + 10, y + h - 42, 0x666666);
    }

    // Returns next y, but also used for int sliders by casting.
    private int slider(DrawContext ctx, int x, int y, int w, String name, double value, double min, double max, int mouseX, int mouseY) {
        int accent = 0xFF00D4FF;
        ctx.fill(x, y, x + w, y + 18, 0xFF0F0F1A);
        ctx.fill(x, y, x + 2, y + 18, accent);
        ctx.drawTextWithShadow(textRenderer, "§7" + name, x + 8, y + 5, 0xCCCCCC);

        int sx = x + 160;
        int sw = w - 220;
        double pct = (value - min) / (max - min);
        pct = Math.max(0, Math.min(1, pct));

        ctx.fill(sx, y + 7, sx + sw, y + 11, 0xFF1A1A2E);
        int fw = (int) (sw * pct);
        ctx.fill(sx, y + 7, sx + fw, y + 11, accent);
        ctx.fill(sx + fw - 2, y + 6, sx + fw + 2, y + 12, 0xFFFFFFFF);

        String v = (max <= 255 && min >= 0 && Math.floor(min) == min && Math.floor(max) == max)
            ? String.valueOf((int) Math.round(value))
            : String.format("%.2f", value);
        ctx.drawTextWithShadow(textRenderer, "§b" + v, x + w - 50, y + 5, 0xFFFFFF);

        return y + 22;
    }

    private void drawCategoryRow(DrawContext ctx, int x, int y, int w, int mouseX, int mouseY) {
        int itemW = 62;
        int gap = 6;
        int cx = x;
        for (Category c : Category.values()) {
            int accent = GuiColors.getCategoryAccent(c);
            boolean sel = c == selectedCategory;
            ctx.fill(cx, y, cx + itemW, y + 16, sel ? GuiColors.blend(0xFF1A1A2E, accent, 0.25f) : 0xFF1A1A2E);
            ctx.fill(cx, y, cx + 2, y + 16, accent);
            ctx.drawCenteredTextWithShadow(textRenderer, c.displayName, cx + itemW / 2, y + 4, 0xFFFFFF);
            cx += itemW + gap;
            if (cx > x + w - itemW) break;
        }
    }

    private void drawButton(DrawContext ctx, int x, int y, int w, int h, String text, int accent) {
        ctx.fill(x, y, x + w, y + h, 0xFF1A1A2E);
        ctx.fill(x, y, x + 2, y + h, accent);
        ctx.drawCenteredTextWithShadow(textRenderer, text, x + w / 2, y + 5, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = Math.min(420, this.width - 40);
        int h = Math.min(260, this.height - 40);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        int btnY = y + h - 28;

        if (inside(mouseX, mouseY, x + 10, btnY, 80, 18)) {
            TheBlindedClient.getInstance().saveGuiConfig();
            return true;
        }
        if (inside(mouseX, mouseY, x + w - 90, btnY, 80, 18)) {
            MinecraftClient.getInstance().setScreen(parent);
            return true;
        }

        int rowY = y + 36 + 22 + 22 + 22;
        int catX = x + 150;
        int catY = rowY;
        int itemW = 62;
        int gap = 6;
        int cx = catX;
        for (Category c : Category.values()) {
            if (inside(mouseX, mouseY, cx, catY, itemW, 16)) {
                selectedCategory = c;
                return true;
            }
            cx += itemW + gap;
            if (cx > catX + (w - 160) - itemW) break;
        }

        // Dragging sliders happens in mouseDragged; we just allow it.
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button != 0) return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);

        int w = Math.min(420, this.width - 40);
        int h = Math.min(260, this.height - 40);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        int sx = x + 10 + 160;
        int sw = (w - 20) - 220;

        // UI Scale slider row
        double p1 = pct(mouseX, sx, sw);
        if (inside(mouseX, mouseY, x + 10, y + 36, w - 20, 18)) {
            cfg.uiScale = 0.75 + (1.5 - 0.75) * p1;
            return true;
        }
        // Overlay alpha
        double p2 = pct(mouseX, sx, sw);
        if (inside(mouseX, mouseY, x + 10, y + 58, w - 20, 18)) {
            cfg.overlayAlpha = (int) Math.round(0 + (120 - 0) * p2);
            return true;
        }
        // Panel alpha
        double p3 = pct(mouseX, sx, sw);
        if (inside(mouseX, mouseY, x + 10, y + 80, w - 20, 18)) {
            cfg.panelAlpha = (int) Math.round(120 + (255 - 120) * p3);
            return true;
        }

        // Accent RGB sliders
        int base = y + 36 + 22 + 22 + 22 + 20;
        if (inside(mouseX, mouseY, x + 10, base, w - 20, 18)) {
            setAccentComponent('r', (int) Math.round(255 * pct(mouseX, sx, sw)));
            return true;
        }
        if (inside(mouseX, mouseY, x + 10, base + 22, w - 20, 18)) {
            setAccentComponent('g', (int) Math.round(255 * pct(mouseX, sx, sw)));
            return true;
        }
        if (inside(mouseX, mouseY, x + 10, base + 44, w - 20, 18)) {
            setAccentComponent('b', (int) Math.round(255 * pct(mouseX, sx, sw)));
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    private void setAccentComponent(char which, int v) {
        int a = GuiColors.getCategoryAccent(selectedCategory);
        int r = (a >> 16) & 0xFF;
        int g = (a >> 8) & 0xFF;
        int b = a & 0xFF;
        v = Math.max(0, Math.min(255, v));
        if (which == 'r') r = v;
        if (which == 'g') g = v;
        if (which == 'b') b = v;
        setAccent(selectedCategory, 0xFF000000 | (r << 16) | (g << 8) | b);
    }

    private void setAccent(Category c, int argb) {
        switch (c) {
            case COMBAT -> cfg.combatAccent = argb;
            case MOVEMENT -> cfg.movementAccent = argb;
            case RENDER -> cfg.renderAccent = argb;
            case PLAYER -> cfg.playerAccent = argb;
            case WORLD -> cfg.worldAccent = argb;
            case MISC -> cfg.miscAccent = argb;
        }
    }

    private double pct(double mouseX, int sx, int sw) {
        double p = (mouseX - sx) / sw;
        return Math.max(0, Math.min(1, p));
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            MinecraftClient.getInstance().setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }
}

