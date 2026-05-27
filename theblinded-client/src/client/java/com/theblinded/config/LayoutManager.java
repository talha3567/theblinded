package com.theblinded.config;

import com.theblinded.module.Category;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public final class LayoutManager {
    private final Path file;
    private final Map<Category, LayoutConfig.PanelState> states = new EnumMap<>(Category.class);

    public LayoutManager(Path file) {
        this.file = file;
        load();
    }

    public void load() {
        LayoutConfig cfg = JsonConfig.load(file, LayoutConfig.class, new LayoutConfig());
        states.clear();
        for (LayoutConfig.PanelState s : cfg.panels) {
            if (s == null || s.category == null) continue;
            states.put(s.category, s);
        }
    }

    public void save() {
        LayoutConfig cfg = new LayoutConfig();
        cfg.panels.addAll(states.values());
        try {
            JsonConfig.save(file, cfg);
        } catch (IOException ignored) {
        }
    }

    public LayoutConfig.PanelState get(Category category) {
        return states.get(category);
    }

    public void upsert(Category category, int x, int y, boolean collapsed) {
        LayoutConfig.PanelState s = states.get(category);
        if (s == null) {
            s = new LayoutConfig.PanelState();
            s.category = category;
            states.put(category, s);
        }
        s.x = x;
        s.y = y;
        s.collapsed = collapsed;
    }
}

