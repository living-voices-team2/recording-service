package com.livingvoices.recordingservice.recording;

import org.springframework.data.annotation.Id;

public record Community(
        @Id Long id,
        String name
) {}