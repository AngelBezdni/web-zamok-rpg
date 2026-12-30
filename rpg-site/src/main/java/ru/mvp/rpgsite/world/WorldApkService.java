package ru.mvp.rpgsite.world;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import ru.mvp.rpgsite.config.AppHome;

@Service
public class WorldApkService {

    public static final String FILE_NAME = "cruel-world.apk";
    public static final String DOWNLOAD_NAME = "Этот-жестокий-мир.apk";
    public static final String DOWNLOAD_PATH = "/download/cruel-world.apk";

    public boolean available() {
        Path file = file();
        try {
            return file != null && Files.isRegularFile(file) && Files.size(file) > 0;
        } catch (Exception ignored) {
            return false;
        }
    }

    public Path file() {
        for (Path candidate : candidates()) {
            if (candidate != null && Files.isRegularFile(candidate)) {
                return candidate.toAbsolutePath().normalize();
            }
        }
        return null;
    }

    private List<Path> candidates() {
        List<Path> paths = new ArrayList<>();
        Path home = AppHome.directory();
        paths.add(home.resolve("downloads").resolve(FILE_NAME));
        Path root = home.getParent();
        if (root != null) {
            paths.add(root.resolve("cruel_world").resolve(FILE_NAME));
            paths.add(root.resolve("cruel_world").resolve("build").resolve("app").resolve("outputs")
                    .resolve("flutter-apk").resolve("app-release.apk"));
        }
        return paths;
    }
}
