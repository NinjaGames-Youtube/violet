package com.violet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class VioletConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("violet.json");
    private static VioletConfig instance;

    public boolean hud = true;
    public boolean fpsCounter = true;
    public double freecamSpeed = 1.0;

    public boolean fpsBoost = false;
    public boolean lowParticles = true;
    public boolean noClouds = true;
    public boolean noShadows = true;
    public boolean noSmoothLighting = true;
    public boolean fastGraphics = true;
    public boolean lowEntityDistance = true;

    public static VioletConfig get() {
        if (instance == null) {
            try {
                if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), VioletConfig.class);
            } catch (Exception ignored) {}
            if (instance == null) instance = new VioletConfig();
        }
        return instance;
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(get())); } catch (Exception ignored) {}
    }
}
