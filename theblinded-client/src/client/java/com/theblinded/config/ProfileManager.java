package com.theblinded.config;

import net.minecraft.client.MinecraftClient;

import com.theblinded.config.UserPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class ProfileManager {
    private final Path profilesDir;

    public ProfileManager(Path profilesDir) {
        this.profilesDir = profilesDir;
        try {
            Files.createDirectories(profilesDir);
        } catch (IOException ignored) {
        }
    }

    public static Path defaultProfilesDir(MinecraftClient mc) {
        return UserPaths.profilesDir(mc);
    }

    public Path profileDir(String name) {
        String safe = sanitize(name);
        return profilesDir.resolve(safe);
    }

    public List<String> listProfiles() {
        try {
            if (!Files.exists(profilesDir)) return List.of();
            List<String> out = new ArrayList<>();
            try (var stream = Files.list(profilesDir)) {
                stream.filter(Files::isDirectory).forEach(p -> out.add(p.getFileName().toString()));
            }
            out.sort(Comparator.naturalOrder());
            return out;
        } catch (IOException e) {
            return List.of();
        }
    }

    public boolean deleteProfile(String name) {
        Path dir = profileDir(name);
        if (!Files.exists(dir)) return false;
        try {
            // delete children first
            try (var walk = Files.walk(dir)) {
                walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                });
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static String sanitize(String name) {
        if (name == null) return "";
        String s = name.trim();
        if (s.isEmpty()) return "";
        s = s.replaceAll("[\\\\/:*?\"<>|]", "_");
        s = s.replaceAll("\\s+", "_");
        if (s.length() > 32) s = s.substring(0, 32);
        return s.toLowerCase(Locale.ROOT);
    }
}

