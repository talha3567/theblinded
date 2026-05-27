package com.theblinded.config;

import net.minecraft.client.MinecraftClient;

import java.nio.file.Path;

public final class UserPaths {
    private UserPaths() {}

    public static String username(MinecraftClient mc) {
        try {
            String u = mc.getSession().getUsername();
            if (u == null || u.isBlank()) return "default";
            return ProfileManager.sanitize(u);
        } catch (Exception e) {
            return "default";
        }
    }

    public static Path userDir(MinecraftClient mc) {
        return mc.runDirectory.toPath()
            .resolve("config")
            .resolve("theblinded")
            .resolve("users")
            .resolve(username(mc));
    }

    public static Path guiPath(MinecraftClient mc) {
        return userDir(mc).resolve("gui.json");
    }

    public static Path friendsPath(MinecraftClient mc) {
        return userDir(mc).resolve("friends.json");
    }

    public static Path layoutPath(MinecraftClient mc) {
        return userDir(mc).resolve("layout.json");
    }

    public static Path profilesDir(MinecraftClient mc) {
        return userDir(mc).resolve("profiles");
    }
}

