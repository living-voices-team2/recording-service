package com.livingvoices.recordingservice.recording;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NewRecording(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 50) String language,
        @NotNull Boolean consentGranted,
        @NotNull Boolean isPublic
) {}