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
    private final RecordingCommunityRepository recordingCommunityRepository;
    private final CommunityUserRepository communityUserRepository;

    public RecordingService(RecordingRepository repository, LanguageRepository languageRepository, RecordingCommunityRepository recordingCommunityRepository, CommunityUserRepository communityUserRepository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.languageRepository = languageRepository;
        this.events = events;
        this.recordingCommunityRepository = recordingCommunityRepository;
        this.communityUserRepository = communityUserRepository;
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

    public Recording getRecording(long id, boolean isCommittee, String username) {

    var recording = repository.findById(id)
            .orElseThrow(() -> new RecordingNotFoundException(id));

    if (RecordingAccess.canAccess(recording.consentGranted(),
            recording.isPublic(), isCommittee)) {
        return recording;
    }

    if (recording.consentGranted() && username != null) {
        var communities = recordingCommunityRepository
                .findByRecordingIdAndStatus(id, "APPROVED");

        for (var community : communities) {
            if (communityUserRepository.existsByCommunityIdAndUsername(
                    community.communityId(), username)) {
                return recording;
            }
        }
    }

    throw new AccessDeniedException("Recording access denied");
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