package com.livingvoices.recordingservice.recording;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NewRecording(
        @NotBlank @Size(max = 255) String title,
        @NotNull @Positive Long languageId,
        @NotNull @Size(min = 1) byte[] recording,
        @NotNull Boolean consentGranted,
        @NotNull Boolean isPublic
) {}