package com.livingvoices.recordingservice.recording;

import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecordingService {

    private final RecordingRepository repository;
    private final ApplicationEventPublisher events;

    public RecordingService(RecordingRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    @Transactional
    public Recording register(String title, String language,
        boolean consentGranted, boolean isPublic, String owner) {

        var recording = repository.save(
                Recording.register(title, language, consentGranted, isPublic, owner));

        events.publishEvent(new RecordingRegistered(
                UUID.randomUUID(), recording.id()));

        return recording;
    }

    public Recording getRecording(long id, boolean isCommittee) {

        var recording = repository.findById(id)
                .orElseThrow(() -> new RecordingNotFoundException(id));

        if (!RecordingAccess.canAccess(recording.consentGranted(),
                recording.isPublic(), isCommittee)) {
            throw new AccessDeniedException("Recording access denied");
        }

        return recording;
    }

    @Transactional
    public Recording updateConsent(long id, boolean consentGranted, boolean isPublic, String owner) {

        var recording = repository.findById(id)
                .orElseThrow(() -> new RecordingNotFoundException(id));

        if (!recording.owner().equals(owner)) {
            throw new AccessDeniedException("You do not own this recording");
        }

        return repository.save(new Recording(
                recording.id(),
                recording.title(),
                recording.language(),
                consentGranted,
                isPublic,
                recording.owner(),
                recording.version()));
    }
}