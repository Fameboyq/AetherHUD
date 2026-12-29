package com.fameboyq.aetherhud.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public final class HudConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("aetherhud");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("aetherhud.json");

    private static HudConfig instance;

    public enum ModuleId {
        PERFORMANCE("FPS & Ping"),
        POSITION("Coordinates"),
        WORLD("Biome & Clock"),
        SPEED("Speed"),
        ARMOR("Armor & Hand"),
        POTIONS("Effects"),
        STATUS("Status");

        public final String displayName;

        ModuleId(String displayName) {
            this.displayName = displayName;
        }
    }

    public static final class ModuleLayout {
        public boolean enabled;
        public int x;
        public int y;

        public ModuleLayout() {
            this(true, 8, 8);
        }

        public ModuleLayout(boolean enabled, int x, int y) {
            this.enabled = enabled;
            this.x = x;
            this.y = y;
        }
    }

    public boolean hudEnabled = true;
    public boolean fullbrightEnabled = false;
    public boolean hideInF3 = true;
    public boolean showNetherCoords = true;
    public boolean durabilityPercent = false;
    public String theme = "OBSIDIAN";
    public float zoomFactor = 4.0f;
    public Map<ModuleId, ModuleLayout> modules = new EnumMap<>(ModuleId.class);

    public HudConfig() {
        applyDefaultLayout();
    }

    public void applyDefaultLayout() {
        if (modules == null) {
            modules = new EnumMap<>(ModuleId.class);
        }
        modules.clear();
        modules.put(ModuleId.PERFORMANCE, new ModuleLayout(true, 8, 8));
        modules.put(ModuleId.POSITION, new ModuleLayout(true, 8, 30));
        modules.put(ModuleId.WORLD, new ModuleLayout(true, 8, 66));
        modules.put(ModuleId.SPEED, new ModuleLayout(true, 8, 88));
        modules.put(ModuleId.ARMOR, new ModuleLayout(true, 8, 114));
        modules.put(ModuleId.POTIONS, new ModuleLayout(true, 8, 224));
        modules.put(ModuleId.STATUS, new ModuleLayout(true, 160, 8));
    }

    public ModuleLayout getModule(ModuleId id) {
        ensureModules();
        return modules.get(id);
    }

    private void ensureModules() {
        if (modules == null) {
            modules = new EnumMap<>(ModuleId.class);
        }
        HudConfig defaults = null;
        for (ModuleId id : ModuleId.values()) {
            if (!modules.containsKey(id) || modules.get(id) == null) {
                if (defaults == null) {
                    defaults = new HudConfig();
                }
                modules.put(id, defaults.modules.get(id));
            }
        }
    }

    public static HudConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static HudConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                HudConfig loaded = GSON.fromJson(json, HudConfig.class);
                if (loaded != null) {
                    loaded.ensureModules();
                    if (loaded.theme == null || loaded.theme.isBlank()) {
                        loaded.theme = "OBSIDIAN";
                    }
                    loaded.zoomFactor = Math.max(1.5f, Math.min(12.0f, loaded.zoomFactor));
                    return loaded;
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to load aetherhud.json, using defaults", e);
            }
        }
        HudConfig fresh = new HudConfig();
        fresh.save();
        return fresh;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException e) {
            LOGGER.warn("Failed to save aetherhud.json", e);
        }
    }
}
