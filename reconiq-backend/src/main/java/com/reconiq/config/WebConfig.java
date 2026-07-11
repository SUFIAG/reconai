package com.reconiq.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC Configuration
 * Configures static resource handlers for file serving
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.profile-pictures-dir:./data/uploads/profile-pictures}")
    private String profilePicturesDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve profile pictures from file system
        registry.addResourceHandler("/uploads/profile-pictures/**")
                .addResourceLocations("file:" + profilePicturesDir + "/");
    }
}

