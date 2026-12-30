package ru.mvp.rpgsite.web;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import ru.mvp.rpgsite.world.WorldApkService;

@Controller
public class WorldApkController {

    private final WorldApkService apk;

    public WorldApkController(WorldApkService apk) {
        this.apk = apk;
    }

    @GetMapping("/download/cruel-world.apk")
    public ResponseEntity<FileSystemResource> download() throws Exception {
        Path file = apk.file();
        if (file == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.android.package-archive"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(WorldApkService.DOWNLOAD_NAME, StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .contentLength(Files.size(file))
                .body(new FileSystemResource(file));
    }
}
