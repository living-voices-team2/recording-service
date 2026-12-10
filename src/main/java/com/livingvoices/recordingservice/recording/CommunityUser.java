package com.livingvoices.recordingservice.recording;

import org.springframework.data.annotation.Id;

public record CommunityUser(
        @Id Long id,
        Long communityId,
        String username
) {}