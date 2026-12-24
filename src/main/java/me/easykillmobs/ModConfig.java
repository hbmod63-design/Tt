package me.easykillmobs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    private static final Path FILE =
            FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("easykillmobs.json");

    public boolean autoAim = false;
    public boolean autoAttack = false;
    public boolean autoFirework = false;

    public String targetName = "";

    public double aimRange = 32.0;
    public double attackRange = 4.0;

    public int fireworkInterval = 10;

    public boolean targetPlayers = true;
    public boolean targetMobs = true;

    public static ModConfig load() {
        try {
            if (Files.exists(FILE)) {
                return GSON.fromJson(
                        Files.readString(FILE),
                        ModConfig.class
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ModConfig();
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());

            Files.writeString(
                    FILE,
                    GSON.toJson(this)
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
