package com.theblinded.gui;

import com.theblinded.TheBlindedClient;
import com.theblinded.friends.FriendManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FriendsScreen extends Screen {
    private final Screen parent;
    private final FriendManager friends;

    private String query = "";
    private String input = "";
    private int scroll = 0;
    private String selected = null;

    public FriendsScreen(Screen parent) {
        super(Text.literal("Friends"));
        this.parent = parent;
        this.friends = TheBlindedClient.getInstance().getFriendManager();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(0, 0, this.width, this.height, 0x88000000);

        int w = Math.min(380, this.width - 40);
        int h = Math.min(240, this.height - 40);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        ctx.fill(x, y, x + w, y + h, 0xEE0D0D0D);
        ctx.fill(x, y, x + w, y + 1, 0xFF2A2A4A);
        ctx.fill(x, y + h - 1, x + w, y + h, 0xFF2A2A4A);
        ctx.fill(x, y, x + 1, y + h, 0xFF2A2A4A);
        ctx.fill(x + w - 1, y, x + w, y + h, 0xFF2A2A4A);

        ctx.fillGradient(x + 1, y + 1, x + w - 1, y + 26, 0xFF1A1A2E, 0xFF12122A);
        ctx.fill(x + 1, y + 25, x + w - 1, y + 27, 0xFF00D4FF);

        ctx.drawTextWithShadow(textRenderer, "§b§lFriends", x + 10, y + 8, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§7Count: §a" + friends.all().size(), x + 120, y + 8, 0x888888);

        int inputY = y + 34;
        drawField(ctx, x + 10, inputY, w - 20, "Search", query, mouseX, mouseY);
        drawField(ctx, x + 10, inputY + 18, w - 20, "Name", input, mouseX, mouseY);

        int listX = x + 10;
        int listY = inputY + 42;
        int listW = w - 20;
        int listH = h - 42 - 44;

        ctx.fill(listX, listY, listX + listW, listY + listH, 0xAA0A0A14);
        ctx.enableScissor(listX, listY, listX + listW, listY + listH);

        List<String> filtered = getFiltered();
        int rowH = 14;
        int maxScroll = Math.max(0, filtered.size() * rowH - listH);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        for (int i = 0; i < filtered.size(); i++) {
            int ry = listY + i * rowH - scroll;
            if (ry < listY - rowH || ry > listY + listH) continue;
            String name = filtered.get(i);
            boolean isSel = name.equals(selected);
            if (isSel) ctx.fill(listX, ry, listX + listW, ry + rowH, 0x552266FF);
            ctx.drawTextWithShadow(textRenderer, (isSel ? "§f> " : "§7- ") + "§b" + name, listX + 6, ry + 3, 0xFFFFFF);
        }

        ctx.disableScissor();

        int btnY = y + h - 28;
        drawButton(ctx, x + 10, btnY, 70, 18, "Add", 0xFF44FF88);
        drawButton(ctx, x + 86, btnY, 86, 18, "Remove", 0xFFFF4466);
        drawButton(ctx, x + w - 80, btnY, 70, 18, "Back", 0xFF00D4FF);

        ctx.drawTextWithShadow(textRenderer, "§7Click a name to select • Enter to add • Del to remove • Esc back",
            x + 10, y + h - 40, 0x666666);
    }

    private List<String> getFiltered() {
        String q = query.trim().toLowerCase();
        List<String> list = new ArrayList<>(friends.all());
        list.sort(Comparator.naturalOrder());
        if (q.isEmpty()) return list;
        return list.stream().filter(n -> n.contains(q)).toList();
    }

    private void drawField(DrawContext ctx, int x, int y, int w, String label, String value, int mouseX, int mouseY) {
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = Math.min(380, this.width - 40);
        int h = Math.min(240, this.height - 40);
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
            if (!input.trim().isEmpty()) {
                friends.add(input);
                input = "";
            }
            return true;
        }
        if (inside(mouseX, mouseY, x + 86, btnY, 86, 18)) {
            if (selected != null) friends.remove(selected);
            selected = null;
            return true;
        }

        if (inside(mouseX, mouseY, listX, listY, listW, listH)) {
            int rowH = 14;
            int idx = (int) ((mouseY - listY + scroll) / rowH);
            List<String> filtered = getFiltered();
            if (idx >= 0 && idx < filtered.size()) {
                selected = filtered.get(idx);
                input = selected;
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) (vertical * 10);
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (chr >= 32 && chr != 127) {
            // Shift+Tab isn't available here, keep it simple: typing appends to "Search" unless Ctrl is held
            if ((modifiers & 2) != 0) input += chr; // Ctrl = name input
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
        if (keyCode == 259) {
            if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
            return true;
        }
        if (keyCode == 257) {
            if (!input.trim().isEmpty()) {
                friends.add(input);
                input = "";
            }
            return true;
        }
        if (keyCode == 261) {
            if (selected != null) friends.remove(selected);
            selected = null;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}

