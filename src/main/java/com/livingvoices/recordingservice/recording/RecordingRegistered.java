package com.livingvoices.recordingservice.recording;

import java.util.UUID;

public record RecordingRegistered(
        UUID eventId,
        Long recordingId
) {}