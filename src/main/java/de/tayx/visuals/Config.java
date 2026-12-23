package de.tayx.visuals;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static final String[] SOUNDS = {"Aus", "Ding", "XP", "Pling", "Glocke"};
    public static final String[] HIT_PARTICLES = {"Aus", "Crit", "Magie", "Herzen", "Flammen"};
    public static final String[] KILLS = {"Aus", "Blitz-Sound", "Totem", "Seelen", "Feuerwerk"};
    public static final String[] HATS = {"Aus", "Heiligenschein", "Kegelhut"};
    public static final String[] TRAILS = {"Aus", "End-Stab", "Herzen", "Seelenfeuer"};

    public static int sound = 1;
    public static int hitParticle = 1;
    public static int kill = 2;
    public static int hat = 1;
    public static int trail = 0;
    public static int eco = 1;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("tayxvisuals.properties");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
        } catch (IOException e) {
            return;
        }
        sound = read(p, "sound", sound, SOUNDS.length);
        hitParticle = read(p, "hitParticle", hitParticle, HIT_PARTICLES.length);
        kill = read(p, "kill", kill, KILLS.length);
        hat = read(p, "hat", hat, HATS.length);
        trail = read(p, "trail", trail, TRAILS.length);
        eco = read(p, "eco", eco, 2);
    }

    private static int read(Properties p, String key, int fallback, int size) {
        try {
            return Math.floorMod(Integer.parseInt(p.getProperty(key, "")), size);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("sound", String.valueOf(sound));
        p.setProperty("hitParticle", String.valueOf(hitParticle));
        p.setProperty("kill", String.valueOf(kill));
        p.setProperty("hat", String.valueOf(hat));
        p.setProperty("trail", String.valueOf(trail));
        p.setProperty("eco", String.valueOf(eco));
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Tayx Visuals");
        } catch (IOException e) {
            System.err.println("[Tayx Visuals] Speichern fehlgeschlagen: " + e.getMessage());
        }
    }
}
