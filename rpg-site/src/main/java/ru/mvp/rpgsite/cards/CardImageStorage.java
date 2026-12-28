package ru.mvp.rpgsite.cards;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.mvp.rpgsite.common.BusinessException;

@Service
public class CardImageStorage {

    public Path directory() {
        Path dir = Path.of("card-images").toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException ex) {
            throw new BusinessException("Не удалось открыть папку изображений карт.");
        }
        return dir;
    }

    public Path file(String filename) {
        if (filename == null || filename.isBlank()) {
            return null;
        }
        Path path = directory().resolve(filename).normalize();
        if (!path.startsWith(directory())) {
            throw new BusinessException("Некорректное имя файла изображения.");
        }
        return path;
    }

    public boolean exists(String filename) {
        Path path = file(filename);
        return path != null && Files.isRegularFile(path);
    }

    public String expectedName(String raceCode, String code) {
        return raceCode.toLowerCase(Locale.ROOT) + "-" + code.toLowerCase(Locale.ROOT) + ".png";
    }

    public String save(String expectedName, MultipartFile upload) {
        if (upload == null || upload.isEmpty()) {
            return expectedName;
        }
        String original = upload.getOriginalFilename() == null ? "" : upload.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!(original.endsWith(".png") || original.endsWith(".jpg") || original.endsWith(".jpeg") || original.endsWith(".webp"))) {
            throw new BusinessException("Загрузите изображение PNG, JPG или WEBP.");
        }
        try {
            Files.copy(upload.getInputStream(), file(expectedName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BusinessException("Не удалось сохранить изображение карты.");
        }
        return expectedName;
    }
}
