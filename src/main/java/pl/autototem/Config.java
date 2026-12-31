package pl.autototem;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean enabled = true;
    public boolean always = true;
    public boolean elytra = true;
    public boolean fall = true;
    public int health = 10;
    public int delay = 2;
    public int hue = 190;
    public int alpha = 55;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autototem.json");

    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            return c != null ? c : new Config();
        } catch (Exception e) {
            return new Config();
        }
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
