package com.theblinded.friends;

import com.theblinded.config.JsonConfig;
import com.theblinded.config.UserPaths;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class FriendManager {
    private final Set<String> friendsLower = new LinkedHashSet<>();
    private final Path file;

    public FriendManager(Path file) {
        this.file = file;
        load();
    }

    public void load() {
        FriendsConfig cfg = JsonConfig.load(file, FriendsConfig.class, new FriendsConfig());
        friendsLower.clear();
        for (String f : cfg.friends) {
            String n = normalize(f);
            if (!n.isEmpty()) friendsLower.add(n);
        }
    }

    public void save() {
        FriendsConfig cfg = new FriendsConfig();
        cfg.friends.addAll(friendsLower);
        try {
            JsonConfig.save(file, cfg);
        } catch (IOException ignored) {
        }
    }

    public boolean isFriend(String name) {
        return friendsLower.contains(normalize(name));
    }

    public boolean add(String name) {
        String n = normalize(name);
        if (n.isEmpty()) return false;
        boolean added = friendsLower.add(n);
        if (added) save();
        return added;
    }

    public boolean remove(String name) {
        String n = normalize(name);
        boolean removed = friendsLower.remove(n);
        if (removed) save();
        return removed;
    }

    public Set<String> all() {
        return Collections.unmodifiableSet(friendsLower);
    }

    public void replaceAll(Collection<String> names) {
        friendsLower.clear();
        if (names != null) {
            for (String n : names) {
                String norm = normalize(n);
                if (!norm.isEmpty()) friendsLower.add(norm);
            }
        }
        save();
    }

    private static String normalize(String name) {
        if (name == null) return "";
        return name.trim().toLowerCase(Locale.ROOT);
    }

    public static Path defaultFile(MinecraftClient mc) {
        return UserPaths.friendsPath(mc);
    }
}

