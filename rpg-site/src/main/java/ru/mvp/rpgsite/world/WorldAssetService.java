package ru.mvp.rpgsite.world;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import ru.mvp.rpgsite.cards.CardImageStorage;
import ru.mvp.rpgsite.common.BusinessException;

@Service
public class WorldAssetService {

    private final CardImageStorage images;
    private volatile Map<String, Object> cached;
    private volatile Instant cachedAt = Instant.EPOCH;

    public WorldAssetService(CardImageStorage images) {
        this.images = images;
    }

    public synchronized Map<String, Object> manifest() {
        if (cached != null && cachedAt.isAfter(Instant.now().minusSeconds(30))) {
            return cached;
        }
        Path root = images.directory();
        List<Map<String, Object>> files = new ArrayList<>();
        long total = 0;
        try (Stream<Path> walk = Files.walk(root)) {
            List<Path> paths = walk
                    .filter(Files::isRegularFile)
                    .filter(path -> !root.relativize(path).toString().replace('\\', '/').startsWith(".card/"))
                    .sorted(Comparator.comparing(path -> root.relativize(path).toString()))
                    .toList();
            for (Path path : paths) {
                String relative = root.relativize(path).toString().replace('\\', '/');
                if (!allowed(relative)) {
                    continue;
                }
                Path served = servedFile(relative);
                long size = Files.size(served);
                total += size;
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("path", relative);
                item.put("size", size);
                item.put("sha256", sha256(served));
                files.add(item);
            }
        } catch (IOException ex) {
            throw new BusinessException("Не удалось собрать пакет картинок.");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("version", Integer.toHexString(files.hashCode()) + "-" + files.size());
        body.put("fileCount", files.size());
        body.put("totalBytes", total);
        body.put("files", files);
        cached = body;
        cachedAt = Instant.now();
        return body;
    }

    public Path resolve(String relative) {
        if (relative == null || relative.isBlank() || relative.contains("..")) {
            throw new BusinessException("Некорректное имя файла изображения.");
        }
        String clean = relative.replace('\\', '/');
        if (clean.startsWith("/")) {
            clean = clean.substring(1);
        }
        if (!allowed(clean)) {
            throw new BusinessException("Некорректное имя файла изображения.");
        }
        Path path = servedFile(clean);
        if (path == null || !Files.isRegularFile(path)) {
            throw new BusinessException("Картинка не найдена.");
        }
        return path;
    }

    private Path servedFile(String relative) {
        if (relative.startsWith("battle/")) {
            return images.file(relative);
        }
        return images.cardFile(relative);
    }

    private static boolean allowed(String relative) {
        String lower = relative.toLowerCase(Locale.ROOT);
        return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp");
    }

    private static String sha256(Path path) {
        try (InputStream in = Files.newInputStream(path)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) >= 0) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (IOException | NoSuchAlgorithmException ex) {
            throw new BusinessException("Не удалось проверить картинку.");
        }
    }
}
