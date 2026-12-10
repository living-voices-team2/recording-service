package com.livingvoices.recordingservice.recording;

import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RecordingService {

    private final RecordingRepository repository;
    private final LanguageRepository languageRepository;
    private final ApplicationEventPublisher events;

    public RecordingService(RecordingRepository repository, LanguageRepository languageRepository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.languageRepository = languageRepository;
        this.events = events;
    }

    @Transactional
    public Recording register(String title, Long languageId, byte[] recording,
        boolean consentGranted, boolean isPublic, String owner) {

        if (!languageRepository.existsById(languageId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Language not found");
        }
        
        var saved = repository.save(
                Recording.register(title, languageId, recording, consentGranted, isPublic, owner));

        events.publishEvent(new RecordingRegistered(
                UUID.randomUUID(), saved.id()));

        return saved;
    }

    public Recording getRecording(long id, boolean isCommittee) {
        var recording = repository.findById(id).orElseThrow(() -> new RecordingNotFoundException(id));

        if (!RecordingAccess.canAccess(recording.consentGranted(),
                recording.isPublic(), isCommittee)) {
            throw new AccessDeniedException("Recording access denied");
        }

        return recording;
    }

    @Transactional
    public Recording updateConsent(long id, boolean consentGranted, boolean isPublic, String owner) {
        var recording = repository.findById(id).orElseThrow(() -> new RecordingNotFoundException(id));

        if (!recording.owner().equals(owner)) {
            throw new AccessDeniedException("You do not own this recording");
        }

        return repository.save(new Recording(
                recording.id(),
                recording.title(),
                recording.languageId(),
                recording.recording(),
                consentGranted,
                isPublic,
                recording.owner(),
                recording.version()));
    }
}