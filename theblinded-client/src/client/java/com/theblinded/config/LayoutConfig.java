package com.theblinded.config;

import com.theblinded.module.Category;

import java.util.ArrayList;
import java.util.List;

public class LayoutConfig {
    public List<PanelState> panels = new ArrayList<>();

    public static class PanelState {
        public Category category;
        public int x;
        public int y;
        public boolean collapsed;
    }
}

