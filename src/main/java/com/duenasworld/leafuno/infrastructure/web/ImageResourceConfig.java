package com.duenasworld.leafuno.infrastructure.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Veröffentlicht die gebündelten Artenbilder unter einer eigenen URL.
 * Die Dateien liegen im Klassenpfad und werden von Spring als statische Ressourcen ausgeliefert.
 */
@Configuration
public class ImageResourceConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/species-images/**")
                .addResourceLocations("classpath:/data/images/species/");
    }
}