package com.livingvoices.recordingservice.recording;

import org.springframework.data.annotation.Id;

public record Language(
        @Id Long id,
        String name
) {}