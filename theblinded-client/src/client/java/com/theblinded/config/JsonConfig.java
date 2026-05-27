package com.theblinded.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JsonConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private JsonConfig() {}

    public static <T> T load(Path path, Class<T> clazz, T fallback) {
        if (path == null) return fallback;
        if (!Files.exists(path)) return fallback;

        try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            T v = GSON.fromJson(r, clazz);
            return v != null ? v : fallback;
        } catch (IOException | JsonSyntaxException e) {
            return fallback;
        }
    }

    public static void save(Path path, Object value) throws IOException {
        if (path == null) return;
        Files.createDirectories(path.getParent());
        try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            GSON.toJson(value, w);
        }
    }
}

