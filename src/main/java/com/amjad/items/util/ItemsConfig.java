package com.amjad.items.util;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;

public final class ItemsConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("amjad-items.properties");
    private static final Set<String> FAVORITES = new LinkedHashSet<>();
    public static boolean compactMode = false;
    public static boolean favoritesOnly = false;
    public static String lastSearch = "";
    private ItemsConfig() { }
    public static void load() {
        Properties p = new Properties();
        if (!Files.exists(FILE)) return;
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            compactMode = Boolean.parseBoolean(p.getProperty("compactMode", "false"));
            favoritesOnly = Boolean.parseBoolean(p.getProperty("favoritesOnly", "false"));
            lastSearch = p.getProperty("lastSearch", "");
            String saved = p.getProperty("favorites", "");
            FAVORITES.clear();
            if (!saved.isEmpty()) for (String id : saved.split(",")) FAVORITES.add(id.trim());
        } catch (Exception e) { System.err.println("[AMJAD ITEMS] Config load: " + e.getMessage()); }
    }
    public static void save() {
        Properties p = new Properties();
        p.setProperty("compactMode", Boolean.toString(compactMode));
        p.setProperty("favoritesOnly", Boolean.toString(favoritesOnly));
        p.setProperty("lastSearch", lastSearch);
        p.setProperty("favorites", String.join(",", FAVORITES));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "AMJAD ITEMS settings"); }
        } catch (Exception e) { System.err.println("[AMJAD ITEMS] Config save: " + e.getMessage()); }
    }
    public static boolean isFavorite(Identifier id) { return FAVORITES.contains(id.toString()); }
    public static void toggleFavorite(Identifier id) {
        if (!FAVORITES.add(id.toString())) FAVORITES.remove(id.toString());
        save();
    }
}
