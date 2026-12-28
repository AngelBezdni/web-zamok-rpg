package ru.mvp.rpgsite.cards;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.mvp.rpgsite.common.BusinessException;

@Service
public class CardImageStorage {

    public static final int CARD_WIDTH = 640;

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

    public String expectedSpellName(String code) {
        return "spell-" + code.toLowerCase(Locale.ROOT) + ".png";
    }

    public String displayUrl(String relativeFile) {
        if (relativeFile == null || relativeFile.isBlank() || !exists(relativeFile)) {
            return null;
        }
        return "/cards/images/card/" + relativeFile + "?v=" + CARD_WIDTH;
    }

    public Path cardFile(String relativeFile) {
        Path source = file(relativeFile);
        if (source == null || !Files.isRegularFile(source)) {
            return source;
        }
        Path cacheRoot = directory().resolve(".card").resolve(String.valueOf(CARD_WIDTH));
        Path target = cacheRoot.resolve(relativeFile).normalize();
        if (!target.startsWith(cacheRoot)) {
            throw new BusinessException("Некорректное имя файла изображения.");
        }
        try {
            if (Files.isRegularFile(target) && Files.getLastModifiedTime(target).compareTo(Files.getLastModifiedTime(source)) >= 0) {
                return target;
            }
            Files.createDirectories(target.getParent());
            writeCardImage(source, target);
            return target;
        } catch (IOException ex) {
            return source;
        }
    }

    public String variantFile(String imageFile, String variant) {
        if (imageFile == null || imageFile.isBlank() || variant == null || variant.isBlank() || "healthy".equals(variant)) {
            return imageFile;
        }
        if (!"wounded".equals(variant) && !"dead".equals(variant)) {
            throw new BusinessException("Некорректный вариант изображения карты.");
        }
        return variant + "/" + imageFile;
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
            Path derived = directory().resolve(".card").resolve(String.valueOf(CARD_WIDTH)).resolve(expectedName).normalize();
            Files.deleteIfExists(derived);
        } catch (IOException ex) {
            throw new BusinessException("Не удалось сохранить изображение карты.");
        }
        return expectedName;
    }

    private void writeCardImage(Path source, Path target) throws IOException {
        BufferedImage input = ImageIO.read(source.toFile());
        if (input == null) {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return;
        }
        int width = input.getWidth();
        int height = input.getHeight();
        if (width <= CARD_WIDTH) {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return;
        }
        BufferedImage current = input;
        while (current.getWidth() / 2 >= CARD_WIDTH) {
            current = scale(current, current.getWidth() / 2, Math.max(1, current.getHeight() / 2));
        }
        int targetHeight = Math.max(1, Math.round(height * (CARD_WIDTH / (float) width)));
        BufferedImage card = scale(current, CARD_WIDTH, targetHeight);
        ImageIO.write(card, "png", target.toFile());
    }

    private BufferedImage scale(BufferedImage source, int width, int height) {
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaled.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        graphics.drawImage(source, 0, 0, width, height, null);
        graphics.dispose();
        return scaled;
    }
}
