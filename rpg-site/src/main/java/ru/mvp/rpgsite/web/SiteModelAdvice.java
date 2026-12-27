package ru.mvp.rpgsite.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import ru.mvp.rpgsite.config.AppProperties;

@ControllerAdvice
public class SiteModelAdvice {

    private final AppProperties properties;

    public SiteModelAdvice(AppProperties properties) {
        this.properties = properties;
    }

    @ModelAttribute("company")
    public AppProperties.Company company() {
        return properties.getCompany();
    }

    @ModelAttribute("botUrl")
    public String botUrl() {
        return properties.getTelegram().botUrl();
    }
}
