package com.livingvoices.recordingservice.recording;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;

public record Recording(
    @Id Long id, String title, String language, boolean consentGranted,
    boolean isPublic, String owner, @Version int version) {
    
    public static Recording register(
        String title, String language, boolean consentGranted, boolean isPublic, String owner) {

        return new Recording(null, title, language,
                consentGranted, isPublic, owner, 0);
    }
}