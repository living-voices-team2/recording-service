package com.livingvoices.recordingservice.recording;

import jakarta.validation.constraints.NotNull;

public record UpdateConsent(
        @NotNull Boolean consentGranted,
        @NotNull Boolean isPublic
) {}