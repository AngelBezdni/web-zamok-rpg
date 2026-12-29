package ru.mvp.rpgsite.config;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class AppHome {

    private static volatile Path home;

    private AppHome() {
    }

    public static Path directory() {
        Path cached = home;
        if (cached != null) {
            return cached;
        }
        synchronized (AppHome.class) {
            if (home == null) {
                home = detect();
            }
            return home;
        }
    }

    public static Path resolve(String relative) {
        return directory().resolve(relative).toAbsolutePath().normalize();
    }

    public static Path envFile() {
        return resolve(".env");
    }

    private static Path detect() {
        for (Path start : starts()) {
            Path found = walk(start);
            if (found != null) {
                return found;
            }
        }
        return Path.of("").toAbsolutePath().normalize();
    }

    private static List<Path> starts() {
        List<Path> starts = new ArrayList<>();
        starts.add(Path.of("").toAbsolutePath().normalize());
        try {
            URI location = AppHome.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            Path code = Path.of(location).toAbsolutePath().normalize();
            starts.add(Files.isRegularFile(code) ? code.getParent() : code);
        } catch (Exception ignored) {
            // IDEA or Maven may hide the class location; working directory is enough then.
        }
        return starts;
    }

    private static Path walk(Path start) {
        Path current = start;
        for (int i = 0; i < 8 && current != null; i++) {
            if (isAppHome(current)) {
                return current;
            }
            Path nested = current.resolve("rpg-site");
            if (isAppHome(nested)) {
                return nested;
            }
            current = current.getParent();
        }
        return null;
    }

    private static boolean isAppHome(Path dir) {
        return dir != null
                && Files.isRegularFile(dir.resolve("pom.xml"))
                && Files.isRegularFile(dir.resolve(".env"));
    }
}
