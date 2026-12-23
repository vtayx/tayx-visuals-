package de.tayx.visuals;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

// Stellt die Grafikoptionen auf FPS und merkt sich die alten Werte
public final class Optimizer {
    private static Path backup() {
        return FabricLoader.getInstance().getConfigDir().resolve("tayxvisuals-backup.properties");
    }

    public static boolean active() {
        return Files.exists(backup());
    }

    public static void toggle(MinecraftClient client) {
        try {
            if (active()) restore(client.options);
            else apply(client.options);
            client.options.write();
        } catch (IOException | RuntimeException e) {
            System.err.println("[Tayx Visuals] FPS Boost fehlgeschlagen: " + e.getMessage());
        }
    }

    private static void apply(GameOptions o) throws IOException {
        Properties p = new Properties();
        p.setProperty("view", String.valueOf(o.getViewDistance().getValue()));
        p.setProperty("simulation", String.valueOf(o.getSimulationDistance().getValue()));
        p.setProperty("entityDistance", String.valueOf(o.getEntityDistanceScaling().getValue()));
        p.setProperty("shadows", String.valueOf(o.getEntityShadows().getValue()));
        p.setProperty("particles", o.getParticles().getValue().name());
        p.setProperty("clouds", o.getCloudRenderMode().getValue().name());
        p.setProperty("vsync", String.valueOf(o.getEnableVsync().getValue()));
        p.setProperty("maxFps", String.valueOf(o.getMaxFps().getValue()));
        p.setProperty("blend", String.valueOf(o.getBiomeBlendRadius().getValue()));
        try (Writer w = Files.newBufferedWriter(backup())) {
            p.store(w, "Einstellungen vor dem FPS Boost");
        }

        o.getViewDistance().setValue(Math.min(6, o.getViewDistance().getValue()));
        o.getSimulationDistance().setValue(5);
        o.getEntityDistanceScaling().setValue(0.75);
        o.getEntityShadows().setValue(false);
        // nicht MINIMAL, sonst verschwinden die Effekte
        o.getParticles().setValue(ParticlesMode.DECREASED);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260);
        o.getBiomeBlendRadius().setValue(0);
    }

    private static void restore(GameOptions o) throws IOException {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(backup())) {
            p.load(r);
        }
        o.getViewDistance().setValue(Integer.parseInt(p.getProperty("view")));
        o.getSimulationDistance().setValue(Integer.parseInt(p.getProperty("simulation")));
        o.getEntityDistanceScaling().setValue(Double.parseDouble(p.getProperty("entityDistance")));
        o.getEntityShadows().setValue(Boolean.parseBoolean(p.getProperty("shadows")));
        o.getParticles().setValue(ParticlesMode.valueOf(p.getProperty("particles")));
        o.getCloudRenderMode().setValue(CloudRenderMode.valueOf(p.getProperty("clouds")));
        o.getEnableVsync().setValue(Boolean.parseBoolean(p.getProperty("vsync")));
        o.getMaxFps().setValue(Integer.parseInt(p.getProperty("maxFps")));
        o.getBiomeBlendRadius().setValue(Integer.parseInt(p.getProperty("blend")));
        Files.delete(backup());
    }
}
