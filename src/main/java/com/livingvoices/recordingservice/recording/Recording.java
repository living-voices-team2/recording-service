package com.livingvoices.recordingservice.recording;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;

public record Recording(
    @Id Long id, String title, Long languageId, @JsonIgnore byte[] recording, boolean consentGranted, boolean isPublic, String owner, @Version int version) {

    public static Recording register( String title, Long languageId, byte[] recording, boolean consentGranted, boolean isPublic, String owner) {
        return new Recording(null, title, languageId, recording, consentGranted, isPublic, owner, 0);
    }
}