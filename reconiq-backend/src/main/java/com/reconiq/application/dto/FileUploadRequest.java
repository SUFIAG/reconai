package com.reconiq.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record FileUploadRequest(
        @NotNull(message = "File content is required")
        byte[] fileContent,

        @NotBlank(message = "File name is required")
        String fileName,

        @NotBlank(message = "Uploaded by is required")
        String uploadedBy
) {}