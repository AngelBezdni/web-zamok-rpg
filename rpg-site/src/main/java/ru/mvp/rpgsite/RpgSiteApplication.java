package ru.mvp.rpgsite;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import ru.mvp.rpgsite.config.AppHome;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RpgSiteApplication {

    public static void main(String[] args) {
        loadEnv();
        SpringApplication.run(RpgSiteApplication.class, args);
    }

    private static void loadEnv() {
        Path envFile = AppHome.envFile();
        if (!Files.isRegularFile(envFile)) {
            return;
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(envFile, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException ex) {
            throw new IllegalStateException("Не удалось прочитать .env в UTF-8.", ex);
        }
        for (String name : properties.stringPropertyNames()) {
            if (System.getenv(name) == null && System.getProperty(name) == null) {
                System.setProperty(name, properties.getProperty(name));
            }
        }
    }
}
