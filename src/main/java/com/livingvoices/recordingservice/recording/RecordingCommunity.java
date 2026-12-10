package com.livingvoices.recordingservice.recording;

import org.springframework.data.annotation.Id;

public record RecordingCommunity(
        @Id Long id,
        Long recordingId,
        Long communityId,
        String status
) {}