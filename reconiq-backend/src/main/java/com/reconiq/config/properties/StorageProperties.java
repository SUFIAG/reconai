package com.reconiq.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;

@Data
@Component
@ConfigurationProperties(prefix = "reconiq.storage")
public class StorageProperties {
    private String uploadDir;

    public Path getUploadPath() {
        return Paths.get(uploadDir);
    }
}