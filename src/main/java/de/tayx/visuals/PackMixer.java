package de.tayx.visuals;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

// Baut aus Teilen vorhandener Packs ein neues Pack "TayxMix"
public final class PackMixer {
    private static final String OUTPUT = "TayxMix";
    private static final String MARKER = "tayx.marker";

    public static final String[] CATEGORIES = {
            "Schwerter", "Werkzeuge", "Bogen", "Rüstung", "Andere Items", "Blöcke", "GUI", "Himmel", "Partikel"};

    // Pfade relativ zu assets/minecraft/textures
    private static final Pattern[] PATTERNS = {
            Pattern.compile("item/[a-z_]+_sword\\.png.*"),
            Pattern.compile("item/[a-z_]+_(pickaxe|axe|shovel|hoe)\\.png.*"),
            Pattern.compile("item/(bow|crossbow)(_[a-z0-9_]+)?\\.png.*"),
            Pattern.compile("(entity/equipment/.*|models/armor/.*|item/[a-z_]+_(helmet|chestplate|leggings|boots)\\.png.*)"),
            Pattern.compile("item/.*"),
            Pattern.compile("block/.*"),
            Pattern.compile("gui/.*"),
            Pattern.compile("environment/.*"),
            Pattern.compile("particle/.*")};

    private static Path packDir() {
        return FabricLoader.getInstance().getGameDir().resolve("resourcepacks");
    }

    public static List<String> scan() {
        List<String> packs = new ArrayList<>();
        try (Stream<Path> files = Files.list(packDir())) {
            files.filter(p -> !p.getFileName().toString().equals(OUTPUT))
                    .filter(p -> p.getFileName().toString().endsWith(".zip") || Files.exists(p.resolve("pack.mcmeta")))
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .forEach(packs::add);
        } catch (IOException e) {
            System.err.println("[Tayx Visuals] Packs nicht lesbar: " + e.getMessage());
        }
        return packs;
    }

    // choice[i] = Pack-Name für Kategorie i oder null
    public static String build(String[] choice) {
        Path out = packDir().resolve(OUTPUT);
        try {
            if (Files.exists(out)) {
                // nur selbst erstellte Ordner löschen
                if (!Files.exists(out.resolve(MARKER))) return "Ordner TayxMix existiert schon, bitte umbenennen";
                delete(out);
            }
            Files.createDirectories(out);
            Files.writeString(out.resolve(MARKER), "Tayx Visuals");
            Files.writeString(out.resolve("pack.mcmeta"),
                    "{\"pack\":{\"description\":\"Tayx Mix\",\"min_format\":[75,0],\"max_format\":[75,0]}}");

            int copied = 0;
            // pro Kategorie nur die passenden Dateien kopieren; "Andere Items" überschreibt nichts
            for (int i = 0; i < CATEGORIES.length; i++) {
                if (choice[i] == null) continue;
                Path pack = packDir().resolve(choice[i]);
                if (Files.isDirectory(pack)) {
                    copied += copy(pack, out, i);
                } else {
                    try (FileSystem zip = FileSystems.newFileSystem(pack)) {
                        copied += copy(zip.getPath("/"), out, i);
                    }
                }
            }
            return copied + " Dateien. Jetzt TayxMix unter Ressourcenpakete aktivieren (F3+T lädt neu)";
        } catch (IOException | RuntimeException e) {
            return "Fehler: " + e.getMessage();
        }
    }

    private static int copy(Path packRoot, Path out, int category) throws IOException {
        Path textures = packRoot.resolve("assets/minecraft/textures");
        if (!Files.isDirectory(textures)) return 0;
        Path targetRoot = out.resolve("assets/minecraft/textures").normalize();
        List<Path> files;
        try (Stream<Path> walk = Files.walk(textures)) {
            files = walk.filter(Files::isRegularFile).toList();
        }
        int count = 0;
        for (Path file : files) {
            String relative = textures.relativize(file).toString().replace('\\', '/');
            if (!PATTERNS[category].matcher(relative).matches()) continue;
            Path target = targetRoot.resolve(relative).normalize();
            if (!target.startsWith(targetRoot) || category == 4 && isSpecialItem(relative)) continue;
            Files.createDirectories(target.getParent());
            Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
            count++;
        }
        return count;
    }

    // Schwerter, Werkzeuge, Bogen und Rüstung haben eigene Kategorien
    private static boolean isSpecialItem(String relative) {
        for (int i = 0; i < 4; i++) {
            if (PATTERNS[i].matcher(relative).matches()) return true;
        }
        return false;
    }

    private static void delete(Path folder) throws IOException {
        List<Path> all;
        try (Stream<Path> walk = Files.walk(folder)) {
            all = walk.sorted(Comparator.reverseOrder()).toList();
        }
        for (Path path : all) Files.delete(path);
    }
}
