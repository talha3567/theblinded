package com.theblinded.gui;

import com.theblinded.TheBlindedClient;
import com.theblinded.config.ProfileManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public class ProfilesScreen extends Screen {
    private final Screen parent;

    private String query = "";
    private String input = "";
    private int scroll = 0;
    private String selected = null;
    private String status = "";
    private long statusUntil = 0;

    public ProfilesScreen(Screen parent) {
        super(Text.literal("Profiles"));
        this.parent = parent;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(0, 0, this.width, this.height, 0x88000000);

        int w = Math.min(420, this.width - 40);
        int h = Math.min(250, this.height - 40);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        ctx.fill(x, y, x + w, y + h, 0xEE0D0D0D);
        ctx.fillGradient(x + 1, y + 1, x + w - 1, y + 26, 0xFF1A1A2E, 0xFF12122A);
        ctx.fill(x + 1, y + 25, x + w - 1, y + 27, 0xFF00D4FF);

        ctx.drawTextWithShadow(textRenderer, "§b§lProfiles", x + 10, y + 8, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§7Save/Load GUI + Friends", x + 120, y + 8, 0x888888);

        int inputY = y + 34;
        drawField(ctx, x + 10, inputY, w - 20, "Filter", query);
        drawField(ctx, x + 10, inputY + 18, w - 20, "Profile name", input.isEmpty() ? (selected != null ? selected : "") : input);

        int listX = x + 10;
        int listY = inputY + 42;
        int listW = w - 20;
        int listH = h - 42 - 44;

        ctx.fill(listX, listY, listX + listW, listY + listH, 0xAA0A0A14);
        ctx.enableScissor(listX, listY, listX + listW, listY + listH);

        List<String> profiles = getFilteredProfiles();
        int rowH = 14;
        int maxScroll = Math.max(0, profiles.size() * rowH - listH);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        for (int i = 0; i < profiles.size(); i++) {
            int ry = listY + i * rowH - scroll;
            if (ry < listY - rowH || ry > listY + listH) continue;
            String name = profiles.get(i);
            boolean isSel = name.equals(selected);
            if (isSel) ctx.fill(listX, ry, listX + listW, ry + rowH, 0x552266FF);
            ctx.drawTextWithShadow(textRenderer, (isSel ? "§f> " : "§7- ") + "§b" + name, listX + 6, ry + 3, 0xFFFFFF);
        }

        ctx.disableScissor();

        int btnY = y + h - 28;
        drawButton(ctx, x + 10, btnY, 70, 18, "Save", 0xFF44FF88);
        drawButton(ctx, x + 86, btnY, 70, 18, "Load", 0xFF00D4FF);
        drawButton(ctx, x + 162, btnY, 70, 18, "Delete", 0xFFFF4466);
        drawButton(ctx, x + w - 80, btnY, 70, 18, "Back", 0xFF00D4FF);

        if (!status.isEmpty() && System.currentTimeMillis() < statusUntil) {
            ctx.drawTextWithShadow(textRenderer, status, x + 10, y + h - 44, 0xDDDDDD);
        } else if (System.currentTimeMillis() >= statusUntil) {
            status = "";
        }

        ctx.drawTextWithShadow(textRenderer,
            "§7Click select • Enter=Save • L=Load • Del=Delete • Esc=Back",
            x + 10, y + h - 56, 0x666666);
    }

    private List<String> getFilteredProfiles() {
        ProfileManager pm = TheBlindedClient.getInstance().getProfileManager();
        String q = query.trim().toLowerCase();
        List<String> list = pm.listProfiles();
        if (q.isEmpty()) return list;
        return list.stream().filter(n -> n.contains(q)).toList();
    }

    private void drawField(DrawContext ctx, int x, int y, int w, String label, String value) {
        ctx.fill(x, y, x + w, y + 14, 0xFF0F0F1A);
        ctx.fill(x, y, x + 2, y + 14, 0xFF00D4FF);
        String text = value.isEmpty() ? "§8" + label + "..." : "§f" + value + "§7_";
        ctx.drawTextWithShadow(textRenderer, text, x + 6, y + 3, 0xCCCCCC);
    }

    private void drawButton(DrawContext ctx, int x, int y, int w, int h, String text, int accent) {
        ctx.fill(x, y, x + w, y + h, 0xFF1A1A2E);
        ctx.fill(x, y, x + 2, y + h, accent);
        ctx.drawCenteredTextWithShadow(textRenderer, text, x + w / 2, y + 5, 0xFFFFFF);
    }

    private void toast(String msg) {
        status = msg;
        statusUntil = System.currentTimeMillis() + 2500;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = Math.min(420, this.width - 40);
        int h = Math.min(250, this.height - 40);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        int inputY = y + 34;
        int listX = x + 10;
        int listY = inputY + 42;
        int listW = w - 20;
        int listH = h - 42 - 44;
        int btnY = y + h - 28;

        if (inside(mouseX, mouseY, x + w - 80, btnY, 70, 18)) {
            MinecraftClient.getInstance().setScreen(parent);
            return true;
        }

        if (inside(mouseX, mouseY, x + 10, btnY, 70, 18)) {
            return save();
        }
        if (inside(mouseX, mouseY, x + 86, btnY, 70, 18)) {
            return load();
        }
        if (inside(mouseX, mouseY, x + 162, btnY, 70, 18)) {
            return delete();
        }

        if (inside(mouseX, mouseY, listX, listY, listW, listH)) {
            int rowH = 14;
            int idx = (int) ((mouseY - listY + scroll) / rowH);
            List<String> profiles = getFilteredProfiles();
            if (idx >= 0 && idx < profiles.size()) {
                selected = profiles.get(idx);
                input = selected;
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean save() {
        String name = !input.trim().isEmpty() ? input : selected;
        if (name == null || name.trim().isEmpty()) {
            toast("§cEnter a profile name.");
            return true;
        }
        boolean ok = TheBlindedClient.getInstance().saveProfile(name);
        toast(ok ? "§aSaved: §f" + ProfileManager.sanitize(name) : "§cSave failed.");
        selected = ProfileManager.sanitize(name);
        input = selected;
        return true;
    }

    private boolean load() {
        String name = !input.trim().isEmpty() ? input : selected;
        if (name == null || name.trim().isEmpty()) {
            toast("§cSelect a profile.");
            return true;
        }
        boolean ok = TheBlindedClient.getInstance().loadProfile(name);
        toast(ok ? "§aLoaded: §f" + ProfileManager.sanitize(name) : "§cLoad failed.");
        return true;
    }

    private boolean delete() {
        String name = selected;
        if (name == null || name.trim().isEmpty()) {
            toast("§cSelect a profile to delete.");
            return true;
        }
        boolean ok = TheBlindedClient.getInstance().deleteProfile(name);
        toast(ok ? "§aDeleted: §f" + ProfileManager.sanitize(name) : "§cDelete failed.");
        selected = null;
        input = "";
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) (vertical * 10);
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (chr >= 32 && chr != 127) {
            // Ctrl typing goes to name input, otherwise filter
            if ((modifiers & 2) != 0) input += chr;
            else query += chr;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            MinecraftClient.getInstance().setScreen(parent);
            return true;
        }
        if (keyCode == 259 && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            return true;
        }
        if (keyCode == 257) {
            return save();
        }
        if (keyCode == 76) { // L
            return load();
        }
        if (keyCode == 261) {
            return delete();
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}

