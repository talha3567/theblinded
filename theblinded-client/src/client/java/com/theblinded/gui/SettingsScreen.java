package com.theblinded.gui;

import com.theblinded.module.Module;
import com.theblinded.settings.BooleanSetting;
import com.theblinded.settings.DoubleSetting;
import com.theblinded.settings.EnumSetting;
import com.theblinded.settings.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Settings screen for module configuration with category-themed styling.
 */
public class SettingsScreen extends Screen {

    private static final int SETTING_HEIGHT = 22;
    private static final int SETTING_PADDING = 3;

    private final Module module;
    private final List<Setting<?>> settings;
    private final int accent;
    private int scrollOffset = 0;
    private Setting<?> draggingSetting = null;

    public SettingsScreen(Module module) {
        super(Text.literal("Settings - " + module.name));
        this.module = module;
        this.settings = module.getSettings();
        this.accent = GuiColors.getCategoryAccent(module.category);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(0, 0, this.width, this.height, 0x88000000);

        int panelX = Math.max(30, (this.width - 340) / 2);
        int panelY = 25;
        int panelWidth = Math.min(340, this.width - 60);
        int panelHeight = this.height - 50;

        ctx.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xEE0D0D0D);
        ctx.fill(panelX, panelY, panelX + panelWidth, panelY + 1, 0xFF2A2A4A);
        ctx.fill(panelX, panelY + panelHeight - 1, panelX + panelWidth, panelY + panelHeight, 0xFF2A2A4A);
        ctx.fill(panelX, panelY, panelX + 1, panelY + panelHeight, 0xFF2A2A4A);
        ctx.fill(panelX + panelWidth - 1, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF2A2A4A);

        ctx.fillGradient(panelX + 1, panelY + 1, panelX + panelWidth - 1, panelY + 32, 0xFF1A1A2E, GuiColors.darken(accent, 0.2f));
        ctx.fill(panelX + 1, panelY + 31, panelX + panelWidth - 1, panelY + 33, accent);

        ctx.drawTextWithShadow(this.textRenderer, "§b§l" + module.name, panelX + 10, panelY + 8, 0xFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, "§7" + module.category.displayName + " §8| §7" + settings.size() + " settings",
            panelX + 10, panelY + 20, 0x888888);

        if (!module.description.isEmpty()) {
            ctx.drawTextWithShadow(this.textRenderer, "§8" + module.description,
                panelX + 10, panelY + 38, 0x666666);
        }

        int settingsY = panelY + (module.description.isEmpty() ? 40 : 52);
        int settingsX = panelX + 10;
        int settingsWidth = panelWidth - 20;
        int maxScroll = Math.max(0, settings.size() * (SETTING_HEIGHT + SETTING_PADDING) - (panelHeight - 60));
        scrollOffset = Math.min(scrollOffset, maxScroll);

        ctx.enableScissor(panelX + 1, settingsY - 2, panelX + panelWidth - 1, panelY + panelHeight - 20);

        int settingIndex = 0;
        for (Setting<?> setting : settings) {
            int y = settingsY + (settingIndex * (SETTING_HEIGHT + SETTING_PADDING)) - scrollOffset;
            if (y >= settingsY - SETTING_HEIGHT && y <= panelY + panelHeight - 20) {
                renderSetting(ctx, setting, settingsX, y, settingsWidth, mouseX, mouseY);
            }
            settingIndex++;
        }

        ctx.disableScissor();

        ctx.drawTextWithShadow(this.textRenderer,
            "§7Click toggle/slider  §8|  §7Right-click reset  §8|  §7Scroll navigate  §8|  §7ESC back",
            panelX + 10, panelY + panelHeight - 14, 0x666666);
    }

    private void renderSetting(DrawContext ctx, Setting<?> setting, int x, int y, int width, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + SETTING_HEIGHT;
        int bgColor = hovered ? GuiColors.blend(0xFF0F0F1A, accent, 0.1f) : 0xFF0F0F1A;
        ctx.fill(x, y, x + width, y + SETTING_HEIGHT, bgColor);
        ctx.fill(x, y, x + 2, y + SETTING_HEIGHT, accent);

        ctx.drawTextWithShadow(this.textRenderer, setting.name, x + 8, y + 3, 0xFFCCCCCC);
        if (setting.description != null && !setting.description.isEmpty()) {
            String desc = setting.description.length() > 35 ? setting.description.substring(0, 35) + "..." : setting.description;
            ctx.drawTextWithShadow(this.textRenderer, "§8" + desc, x + 8, y + 13, 0x555555);
        }

        if (setting instanceof BooleanSetting bool) {
            renderToggle(ctx, bool.isEnabled(), x + width - 44, y + 5);
        } else if (setting instanceof DoubleSetting dbl) {
            renderSlider(ctx, dbl, x + width - 120, y + 8, 90, mouseX, mouseY);
            ctx.drawTextWithShadow(this.textRenderer, String.format("§b%.2f", dbl.getValue()),
                x + width - 26, y + 7, accent);
        } else if (setting instanceof EnumSetting<?> enm) {
            ctx.fill(x + width - 90, y + 5, x + width - 6, y + SETTING_HEIGHT - 5, 0xFF1A1A2E);
            ctx.drawTextWithShadow(this.textRenderer, "§e" + enm.getValue().toString(),
                x + width - 86, y + 7, accent);
        }
    }

    private void renderToggle(DrawContext ctx, boolean enabled, int x, int y) {
        int trackColor = enabled ? accent : 0xFF333344;
        ctx.fill(x, y, x + 28, y + 12, trackColor);
        int knobX = enabled ? x + 16 : x + 2;
        ctx.fill(knobX, y + 1, knobX + 10, y + 11, 0xFFFFFFFF);
    }

    private void renderSlider(DrawContext ctx, DoubleSetting setting, int x, int y, int width, int mouseX, int mouseY) {
        ctx.fill(x, y, x + width, y + 4, 0xFF1A1A2E);
        int fillWidth = (int) (width * setting.getPercentage());
        ctx.fill(x, y, x + fillWidth, y + 4, accent);
        int knobX = x + fillWidth - 2;
        ctx.fill(knobX, y - 1, knobX + 4, y + 5, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelX = Math.max(30, (this.width - 340) / 2);
        int panelY = 25;
        int panelWidth = Math.min(340, this.width - 60);
        int panelHeight = this.height - 50;
        int settingsY = panelY + (module.description.isEmpty() ? 40 : 52);
        int settingsX = panelX + 10;
        int settingsWidth = panelWidth - 20;

        if (mouseX >= settingsX && mouseX <= settingsX + settingsWidth &&
            mouseY >= settingsY && mouseY <= panelY + panelHeight - 20) {

            int settingIndex = (int) ((mouseY - settingsY + scrollOffset) / (SETTING_HEIGHT + SETTING_PADDING));
            if (settingIndex >= 0 && settingIndex < settings.size()) {
                Setting<?> setting = settings.get(settingIndex);
                if (button == 0) {
                    if (setting instanceof BooleanSetting b) b.setEnabled(!b.isEnabled());
                    else if (setting instanceof DoubleSetting) draggingSetting = setting;
                    else if (setting instanceof EnumSetting<?> e) e.next();
                    return true;
                } else if (button == 1) {
                    setting.reset();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingSetting = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingSetting instanceof DoubleSetting dbl && button == 0) {
            int panelX = Math.max(30, (this.width - 340) / 2);
            int panelWidth = Math.min(340, this.width - 60);
            int sliderX = panelX + panelWidth - 130;
            int sliderWidth = 90;
            double percentage = (mouseX - sliderX) / sliderWidth;
            dbl.setPercentage(Math.max(0, Math.min(1, percentage)));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scrollOffset -= (int) (vertical * 8);
        scrollOffset = Math.max(0, scrollOffset);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(null);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
