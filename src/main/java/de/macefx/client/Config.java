package de.macefx.client;

import com.google.gson.Gson;
import de.macefx.SettingsPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("macefx.json");
    private static final Gson GSON = new Gson();

    public int effect = 1;
    public int intensity = 2;
    public boolean sound = true;
    public boolean smashOnly = true;

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[MaceFx] Config nicht lesbar: " + e.getMessage());
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[MaceFx] Config nicht speicherbar: " + e.getMessage());
        }
    }

    public void send() {
        if (ClientPlayNetworking.canSend(SettingsPayload.ID)) {
            ClientPlayNetworking.send(new SettingsPayload(effect, intensity, sound, smashOnly));
        }
    }
}
