package com.livingvoices.recordingservice.recording;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;

@DataJdbcTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Import(RecordingService.class)
class RecordingRepositoryTests {

@Container
@ServiceConnection
static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:17");

@Autowired
RecordingRepository repository;

@Autowired
RecordingService service;

@Autowired
LanguageRepository languageRepository;

private Long languageId;

private final byte[] recordingData = {1, 2, 3};

@Autowired
CommunityRepository communityRepository;

@Autowired
CommunityUserRepository communityUserRepository;

@Autowired
RecordingCommunityRepository recordingCommunityRepository;

@BeforeEach
void setupLanguage() {
    languageId = languageRepository.save(
            new Language(null, "Spanish")).id();
}

    @Test
    void registerRecording() {
        var recording = service.register(
                "Story", languageId, recordingData, true, true, "committee1");

        var saved = repository.findById(recording.id()).orElseThrow();

        assertThat(saved.title()).isEqualTo("Story");
        assertThat(saved.languageId()).isEqualTo(languageId);
        assertThat(saved.recording()).isEqualTo(recordingData);
        assertThat(saved.owner()).isEqualTo("committee1");
        assertThat(saved.consentGranted()).isTrue();
        assertThat(saved.isPublic()).isTrue();
    }

    @Test
    void recordingAccess() {
        var recording = service.register(
                "Story", languageId, recordingData, true, true, "committee1");

        assertThat(service.getRecording(recording.id(), false, "learner1"))
                .isNotNull();

        service.updateConsent(
                recording.id(), true, false, "committee1");

        assertThatThrownBy(() ->
                service.getRecording(recording.id(), false, "learner1"))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(service.getRecording(recording.id(), true, "committee1"))
                .isNotNull();

        service.updateConsent(
                recording.id(), false, false, "committee1");

        assertThatThrownBy(() ->
                service.getRecording(recording.id(), true, "committee1"))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() ->
                service.getRecording(recording.id(), false, "learner1"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void onlyOwnerCanUpdateConsent() {
        var recording = service.register(
                "Story", languageId, recordingData, true, true, "committee1");

        assertThatThrownBy(() ->
                service.updateConsent(
                        recording.id(), false, false, "committee2"))
                .isInstanceOf(AccessDeniedException.class);

        var saved = repository.findById(recording.id()).orElseThrow();

        assertThat(saved.consentGranted()).isTrue();
        assertThat(saved.isPublic()).isTrue();
        assertThat(saved.recording()).containsExactly(recordingData);
    }

    @Test
    void conflictingUpdate() {
        var recording = repository.save(Recording.register(
                "Story", languageId, recordingData, true, true, "committee1"));

        var first = repository.findById(recording.id()).orElseThrow();
        var second = repository.findById(recording.id()).orElseThrow();

        repository.save(new Recording(
                first.id(), first.title(), first.languageId(), first.recording(),
                false, false, first.owner(), first.version()));

        assertThatThrownBy(() ->
                repository.save(new Recording(
                        second.id(), second.title(), second.languageId(), second.recording(),
                        true, false, second.owner(), second.version())))
                .isInstanceOf(OptimisticLockingFailureException.class);
    }

    @Test
    void communityAccess() {
    var community = communityRepository.save(
            new Community(null, "Spanish Community"));

    var recording = service.register("Story", languageId, recordingData, true, false, "committee1");

    communityUserRepository.save(
            new CommunityUser(null, community.id(), "transcriber1"));

    var relationship = recordingCommunityRepository.save(
            new RecordingCommunity(null, recording.id(), community.id(), "APPROVED"));

    assertThat(service.getRecording(
            recording.id(), false, "transcriber1"))
            .isNotNull();

    assertThatThrownBy(() -> service.getRecording(
            recording.id(), false, "translator1"))
            .isInstanceOf(AccessDeniedException.class);

    recordingCommunityRepository.save(
            new RecordingCommunity(relationship.id(), recording.id(), community.id(), "REVOKED"));

    assertThatThrownBy(() -> service.getRecording(
            recording.id(), false, "transcriber1"))
            .isInstanceOf(AccessDeniedException.class);

    recordingCommunityRepository.save(relationship);

    service.updateConsent(recording.id(), false, false, "committee1");

    assertThatThrownBy(() -> service.getRecording(
            recording.id(), false, "transcriber1"))
            .isInstanceOf(AccessDeniedException.class);
}
}