package ru.mvp.rpgsite.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import ru.mvp.rpgsite.config.AppProperties;
import ru.mvp.rpgsite.world.WorldApkService;

@ControllerAdvice
public class SiteModelAdvice {

    private final AppProperties properties;
    private final WorldApkService apk;

    public SiteModelAdvice(AppProperties properties, WorldApkService apk) {
        this.properties = properties;
        this.apk = apk;
    }

    @ModelAttribute("company")
    public AppProperties.Company company() {
        return properties.getCompany();
    }

    @ModelAttribute("botUrl")
    public String botUrl() {
        return properties.getTelegram().botUrl();
    }

    @ModelAttribute("apkAvailable")
    public boolean apkAvailable() {
        return apk.available();
    }

    @ModelAttribute("apkDownloadPath")
    public String apkDownloadPath() {
        return WorldApkService.DOWNLOAD_PATH;
    }
}
