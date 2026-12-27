package ru.mvp.rpgsite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RpgSiteApplication {

    public static void main(String[] args) {
        SpringApplication.run(RpgSiteApplication.class, args);
    }
}
