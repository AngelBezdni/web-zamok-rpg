package ru.mvp.rpgsite.world;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Principal;
import java.time.Duration;
import java.util.Map;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/world/assets")
public class WorldAssetController {

    private final WorldUsers users;
    private final WorldAssetService assets;

    public WorldAssetController(WorldUsers users, WorldAssetService assets) {
        this.users = users;
        this.assets = assets;
    }

    @GetMapping("/manifest")
    public Map<String, Object> manifest(Principal principal) {
        users.requireUser(principal);
        return assets.manifest();
    }

    @GetMapping("/file/{*path}")
    public ResponseEntity<FileSystemResource> file(Principal principal, @PathVariable("path") String path) throws Exception {
        users.requireUser(principal);
        Path file = assets.resolve(path);
        String name = file.getFileName().toString().toLowerCase();
        MediaType type = name.endsWith(".webp")
                ? MediaType.parseMediaType("image/webp")
                : name.endsWith(".jpg") || name.endsWith(".jpeg")
                ? MediaType.IMAGE_JPEG
                : MediaType.IMAGE_PNG;
        return ResponseEntity.ok()
                .contentType(type)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePrivate())
                .lastModified(Files.getLastModifiedTime(file).toMillis())
                .body(new FileSystemResource(file));
    }
}
