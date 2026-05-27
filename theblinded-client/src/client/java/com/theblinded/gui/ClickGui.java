package com.theblinded.gui;

import com.theblinded.TheBlindedClient;
import com.theblinded.config.LayoutConfig;
import com.theblinded.config.LayoutManager;
import com.theblinded.module.Category;
import com.theblinded.module.Module;
import com.theblinded.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

/**
 * TheBlinded ClickGUI — modern panel-based GUI with search and category colors.
 */
public class ClickGui extends Screen {

    private static final int PANEL_WIDTH = 130;
    private static final int PANEL_HEADER_HEIGHT = 18;
    private static final int MODULE_HEIGHT = 15;
    private static final int PANEL_PADDING = 3;
    private static final int PANEL_GAP = 8;
    private static final int TOP_BAR_HEIGHT = 22;
    private static final int TOP_BTN_W = 64;
    private static final int TOP_BTN_H = 14;

    private final ModuleManager moduleManager;
    private final List<Panel> panels = new ArrayList<>();
    private final MinecraftClient client;

    private Panel dragging = null;
    private int dragOffX, dragOffY;
    private String searchQuery = "";
    private long openTime = System.currentTimeMillis();
    private float uiScale = 1.0f;
    private LayoutManager layout;

    public ClickGui(ModuleManager moduleManager) {
        super(Text.literal("TheBlinded"));
        this.moduleManager = moduleManager;
        this.client = MinecraftClient.getInstance();
        this.layout = TheBlindedClient.getInstance() != null ? TheBlindedClient.getInstance().getLayoutManager() : null;
        initPanels();
    }

    private void initPanels() {
        panels.clear();
        Category[] cats = Category.values();
        int x = 12;
        int y = TOP_BAR_HEIGHT + 8;
        int rowHeight = 0;

        for (Category cat : cats) {
            List<Module> mods = getFilteredModules(cat);
            if (mods.isEmpty()) continue;

            Panel panel = new Panel(cat, mods, x, y);
            if (layout != null) {
                LayoutConfig.PanelState s = layout.get(cat);
                if (s != null) {
                    panel.x = s.x;
                    panel.y = s.y;
                    panel.collapsed = s.collapsed;
                }
            }
            panels.add(panel);

            x += PANEL_WIDTH + PANEL_GAP;
            rowHeight = Math.max(rowHeight, panel.getHeight());

            if (x + PANEL_WIDTH > this.width - 20) {
                x = 12;
                y += rowHeight + PANEL_GAP;
                rowHeight = 0;
            }
        }
    }

    private List<Module> getFilteredModules(Category cat) {
        List<Module> mods = moduleManager.getModulesByCategory(cat);
        if (searchQuery.isEmpty()) return mods;
        return mods.stream()
            .filter(m -> m.name.toLowerCase().contains(searchQuery.toLowerCase()))
            .toList();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        uiScale = TheBlindedClient.getInstance() != null
            ? (float) TheBlindedClient.getInstance().getGuiConfig().uiScale
            : 1.0f;
        uiScale = Math.max(0.75f, Math.min(1.5f, uiScale));

        // Scale the whole GUI (Meteor-like)
        ctx.getMatrices().push();
        ctx.getMatrices().scale(uiScale, uiScale, 1.0f);
        int sx = (int) (mouseX / uiScale);
        int sy = (int) (mouseY / uiScale);

        float fade = Math.min(1.0f, (System.currentTimeMillis() - openTime) / 200.0f);
        renderAnimatedBackground(ctx, fade);
        renderBackground(ctx, sx, sy, delta);
        int baseAlpha = TheBlindedClient.getInstance() != null
            ? TheBlindedClient.getInstance().getGuiConfig().overlayAlpha
            : 0x55;
        baseAlpha = Math.max(0, Math.min(140, baseAlpha));
        int overlayAlpha = (int) (baseAlpha * fade);
        ctx.fill(0, 0, this.width, this.height, (overlayAlpha << 24));

        renderTopBar(ctx, sx, sy);

        for (Panel panel : panels) {
            panel.render(ctx, sx, sy, fade);
        }

        renderModuleInfo(ctx, sx, sy);
        renderTooltip(ctx, sx, sy);
        renderFooter(ctx);

        ctx.getMatrices().pop();
    }

    private void renderAnimatedBackground(DrawContext ctx, float fade) {
        var cfg = TheBlindedClient.getInstance() != null ? TheBlindedClient.getInstance().getGuiConfig() : null;
        int a = cfg != null ? Math.max(10, Math.min(140, cfg.overlayAlpha)) : 0x55;
        a = (int) (a * fade);
        int top = (a << 24) | 0x0A0A14;
        int bottom = (a << 24) | 0x12122A;
        ctx.fillGradient(0, 0, this.width, this.height, top, bottom);

        // subtle moving “stars”
        String user = "default";
        try {
            user = MinecraftClient.getInstance().getSession().getUsername();
        } catch (Exception ignored) {}
        int seed = user.hashCode() ^ (int) (System.currentTimeMillis() / 1000);
        int count = 40;
        long t = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            int s = seed ^ (i * 0x9E3779B9);
            int px = (s & 0x7FFFFFFF) % Math.max(1, this.width);
            int py = ((s >> 8) & 0x7FFFFFFF) % Math.max(1, this.height);
            int drift = (int) ((t / 20 + i * 13) % this.width);
            int x = (px + drift) % Math.max(1, this.width);
            int y = py;
            int alpha = Math.min(255, Math.max(0, a + 40));
            ctx.fill(x, y, x + 1, y + 1, (alpha << 24) | 0xFFFFFF);
        }
    }

    private void renderTopBar(DrawContext ctx, int mouseX, int mouseY) {
        ctx.fillGradient(0, 0, this.width, TOP_BAR_HEIGHT, 0xEE0A0A14, 0xEE12122A);
        ctx.fill(0, TOP_BAR_HEIGHT - 1, this.width, TOP_BAR_HEIGHT, 0xFF00D4FF);

        ctx.drawTextWithShadow(this.textRenderer,
            "§b§lTheBlinded §8| §7v1.0 §8| §a" + moduleManager.getEnabledCount() + " §7active",
            8, 7, 0xFFFFFF);

        // Top buttons: Friends + GUI
        int btnY = 4;
        int guiBtnX = this.width - 160 - 6 - TOP_BTN_W;
        int friendsBtnX = guiBtnX - 6 - TOP_BTN_W;
        int profilesBtnX = friendsBtnX - 6 - TOP_BTN_W;
        drawTopButton(ctx, profilesBtnX, btnY, "Profiles", 0xFFAA66FF, mouseX, mouseY);
        drawTopButton(ctx, friendsBtnX, btnY, "Friends", 0xFF44FF88, mouseX, mouseY);
        drawTopButton(ctx, guiBtnX, btnY, "GUI", 0xFF00D4FF, mouseX, mouseY);

        String searchLabel = searchQuery.isEmpty() ? "§8Search..." : "§f" + searchQuery + "§7_";
        int searchX = this.width - 160;
        ctx.fill(searchX - 4, 4, this.width - 8, TOP_BAR_HEIGHT - 4, 0x88000000);
        ctx.fill(searchX - 4, 4, searchX - 3, TOP_BAR_HEIGHT - 4, 0xFF00D4FF);
        ctx.drawTextWithShadow(this.textRenderer, searchLabel, searchX, 7, 0xCCCCCC);
    }

    private void drawTopButton(DrawContext ctx, int x, int y, String text, int accent, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + TOP_BTN_W && mouseY >= y && mouseY <= y + TOP_BTN_H;
        int bg = hover ? GuiColors.blend(0xFF1A1A2E, accent, 0.15f) : 0xFF1A1A2E;
        ctx.fill(x, y, x + TOP_BTN_W, y + TOP_BTN_H, bg);
        ctx.fill(x, y, x + 2, y + TOP_BTN_H, accent);
        ctx.drawCenteredTextWithShadow(this.textRenderer, text, x + TOP_BTN_W / 2, y + 3, 0xFFFFFF);
    }

    private void renderFooter(DrawContext ctx) {
        int y = this.height - 14;
        ctx.fill(0, y - 2, this.width, this.height, 0xAA0A0A14);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
            "§7Left-click toggle  §8|  §7Right-click settings/collapse  §8|  §7Drag headers  §8|  §7Right Shift close",
            this.width / 2, y, 0x888888);
    }

    private void renderModuleInfo(DrawContext ctx, int mouseX, int mouseY) {
        Module hovered = null;
        for (Panel panel : panels) {
            hovered = panel.getHoveredModule(mouseX, mouseY);
            if (hovered != null) break;
        }

        if (hovered != null) {
            int infoW = 150;
            int infoH = 60;
            int x = 10;
            int y = this.height - infoH - 20;

            ctx.fill(x, y, x + infoW, y + infoH, 0xCC0D0D1A);
            ctx.fill(x, y, x + infoW, y + 2, GuiColors.getCategoryAccent(hovered.category));

            ctx.drawTextWithShadow(this.textRenderer, "§l" + hovered.name, x + 5, y + 8, 0xFFFFFFFF);

            List<String> lines = wrapText(hovered.description, infoW - 10);
            int ly = y + 22;
            for (String line : lines) {
                ctx.drawTextWithShadow(this.textRenderer, "§7" + line, x + 5, ly, 0xFFCCCCCC);
                ly += 10;
            }

            String key = hovered.getKeybind() == -1 ? "NONE" : org.lwjgl.glfw.GLFW.glfwGetKeyName(hovered.getKeybind(), 0);
            if (key == null) key = "KEY " + hovered.getKeybind();
            ctx.drawTextWithShadow(this.textRenderer, "§8Bind: §7" + key, x + 5, y + infoH - 12, 0xFF888888);
        }
    }

    private List<String> wrapText(String text, int width) {
        List<String> lines = new ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            if (this.textRenderer.getWidth(currentLine + " " + word) < width) {
                if (currentLine.length() > 0) currentLine.append(" ");
                currentLine.append(word);
            } else {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder(word);
            }
        }
        if (currentLine.length() > 0) lines.add(currentLine.toString());
        return lines;
    }

    private void renderTooltip(DrawContext ctx, int mouseX, int mouseY) {
        // Tooltip is now replaced by Module Info panel for better richness
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int sx = (int) (mouseX / uiScale);
        int sy = (int) (mouseY / uiScale);

        // Top buttons
        int btnY = 4;
        int guiBtnX = this.width - 160 - 6 - TOP_BTN_W;
        int friendsBtnX = guiBtnX - 6 - TOP_BTN_W;
        int profilesBtnX = friendsBtnX - 6 - TOP_BTN_W;
        if (sy >= btnY && sy <= btnY + TOP_BTN_H) {
            if (sx >= profilesBtnX && sx <= profilesBtnX + TOP_BTN_W) {
                this.client.setScreen(new ProfilesScreen(this));
                return true;
            }
            if (sx >= friendsBtnX && sx <= friendsBtnX + TOP_BTN_W) {
                this.client.setScreen(new FriendsScreen(this));
                return true;
            }
            if (sx >= guiBtnX && sx <= guiBtnX + TOP_BTN_W) {
                this.client.setScreen(new GuiSettingsScreen(this));
                return true;
            }
        }

        for (Panel panel : panels) {
            if (panel.mouseClicked(sx, sy, button)) {
                if (button == 0 && panel.isOnHeader(sx, sy)) {
                    dragging = panel;
                    dragOffX = sx - panel.x;
                    dragOffY = sy - panel.y;
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        persistLayout();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        int sx = (int) (mouseX / uiScale);
        int sy = (int) (mouseY / uiScale);
        if (dragging != null) {
            dragging.x = sx - dragOffX;
            dragging.y = sy - dragOffY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (chr >= 32 && chr != 127) {
            searchQuery += chr;
            initPanels();
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 344 || keyCode == 256) {
            this.close();
            return true;
        }
        if (keyCode == 259 && !searchQuery.isEmpty()) {
            searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            initPanels();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        persistLayout();
        MinecraftClient.getInstance().setScreen(null);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private class Panel {
        final Category category;
        final List<Module> modules;
        int x, y;
        boolean collapsed = false;

        Panel(Category category, List<Module> modules, int x, int y) {
            this.category = category;
            this.modules = modules;
            this.x = x;
            this.y = y;
        }

        int getHeight() {
            if (collapsed) return PANEL_HEADER_HEIGHT;
            return PANEL_HEADER_HEIGHT + modules.size() * MODULE_HEIGHT + PANEL_PADDING;
        }

        boolean isOnHeader(int mx, int my) {
            return mx >= x && mx <= x + PANEL_WIDTH && my >= y && my <= y + PANEL_HEADER_HEIGHT;
        }

        boolean contains(int mx, int my) {
            return mx >= x && mx <= x + PANEL_WIDTH && my >= y && my <= y + getHeight();
        }

        Module getHoveredModule(int mx, int my) {
            if (collapsed || !contains(mx, my) || isOnHeader(mx, my)) return null;
            int relY = my - (y + PANEL_HEADER_HEIGHT);
            int idx = relY / MODULE_HEIGHT;
            if (idx >= 0 && idx < modules.size()) return modules.get(idx);
            return null;
        }

        void render(DrawContext ctx, int mouseX, int mouseY, float fade) {
            // Apply a small slide-in animation based on fade
            int renderY = y + (int) ((1.0f - fade) * 20);

            int h = getHeight();
            int accent = GuiColors.getCategoryAccent(category);
            int bgAlpha = (int) (0xCC * fade);

            ctx.fill(x, renderY, x + PANEL_WIDTH, renderY + h, (bgAlpha << 24) | 0x0D0D0D);
            ctx.fill(x, renderY, x + PANEL_WIDTH, renderY + 1, 0xFF2A2A4A);
            ctx.fill(x, renderY + h - 1, x + PANEL_WIDTH, renderY + h, 0xFF2A2A4A);
            ctx.fill(x, renderY, x + 1, renderY + h, 0xFF2A2A4A);
            ctx.fill(x + PANEL_WIDTH - 1, renderY, x + PANEL_WIDTH, renderY + h, 0xFF2A2A4A);

            ctx.fillGradient(x + 1, renderY + 1, x + PANEL_WIDTH - 1, renderY + PANEL_HEADER_HEIGHT,
                0xFF1A1A2E, GuiColors.darken(accent, 0.15f));
            ctx.fill(x + 1, renderY + PANEL_HEADER_HEIGHT - 2, x + PANEL_WIDTH - 1, renderY + PANEL_HEADER_HEIGHT, accent);

            String arrow = collapsed ? "\u25B6" : "\u25BC";
            String title = arrow + " " + category.displayName + " §8(" + modules.size() + ")";
            ctx.drawTextWithShadow(ClickGui.this.textRenderer, title, x + 5, renderY + 5, 0xFFE0E0FF);

            if (!collapsed) {
                for (int i = 0; i < modules.size(); i++) {
                    Module mod = modules.get(i);
                    int my2 = renderY + PANEL_HEADER_HEIGHT + i * MODULE_HEIGHT;
                    boolean hovered = mouseX >= x + 1 && mouseX <= x + PANEL_WIDTH - 1
                            && mouseY >= my2 && mouseY <= my2 + MODULE_HEIGHT;

                    int bgColor = mod.isEnabled()
                        ? GuiColors.blend(0xFF16213E, accent, 0.15f)
                        : 0xFF0F0F1A;
                    if (hovered) bgColor = GuiColors.brighten(bgColor, 18);

                    ctx.fill(x + 1, my2, x + PANEL_WIDTH - 1, my2 + MODULE_HEIGHT, bgColor);

                    if (mod.isEnabled()) {
                        ctx.fill(x + 1, my2, x + 3, my2 + MODULE_HEIGHT, accent);
                    }

                    int textColor = mod.isEnabled() ? accent : 0xFF888888;
                    String suffix = mod.getSettings().isEmpty() ? "" : " §8*";
                    ctx.drawTextWithShadow(ClickGui.this.textRenderer, mod.name + suffix,
                        x + 6, my2 + 4, textColor);
                }
            }
        }

        boolean mouseClicked(int mx, int my, int button) {
            if (!contains(mx, my)) return false;

            if (isOnHeader(mx, my)) {
                if (button == 1) {
                    collapsed = !collapsed;
                    persistLayout();
                }
                return true;
            }

            if (!collapsed && button == 0) {
                int relY = my - (y + PANEL_HEADER_HEIGHT);
                int idx = relY / MODULE_HEIGHT;
                if (idx >= 0 && idx < modules.size()) {
                    modules.get(idx).toggle();
                }
            } else if (!collapsed && button == 1) {
                int relY = my - (y + PANEL_HEADER_HEIGHT);
                int idx = relY / MODULE_HEIGHT;
                if (idx >= 0 && idx < modules.size()) {
                    Module mod = modules.get(idx);
                    if (!mod.getSettings().isEmpty()) {
                        ClickGui.this.client.setScreen(new SettingsScreen(mod));
                    }
                }
            }
            return true;
        }
    }

    private void persistLayout() {
        if (layout == null) return;
        for (Panel p : panels) {
            layout.upsert(p.category, p.x, p.y, p.collapsed);
        }
        layout.save();
    }
}
