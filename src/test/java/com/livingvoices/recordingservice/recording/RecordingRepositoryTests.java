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

    @Test
    void registerRecording() {
        var recording = service.register(
                "Story", "Spanish", true, true, "committee1");

        var saved = repository.findById(recording.id()).orElseThrow();

        assertThat(saved.title()).isEqualTo("Story");
        assertThat(saved.language()).isEqualTo("Spanish");
        assertThat(saved.owner()).isEqualTo("committee1");
        assertThat(saved.consentGranted()).isTrue();
        assertThat(saved.isPublic()).isTrue();
    }

    @Test
    void recordingAccess() {
        var recording = service.register(
                "Story", "Spanish", true, true, "committee1");

        assertThat(service.getRecording(recording.id(), false))
                .isNotNull();

        service.updateConsent(
                recording.id(), true, false, "committee1");

        assertThatThrownBy(() ->
                service.getRecording(recording.id(), false))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(service.getRecording(recording.id(), true))
                .isNotNull();

        service.updateConsent(
                recording.id(), false, false, "committee1");

        assertThatThrownBy(() ->
                service.getRecording(recording.id(), true))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() ->
                service.getRecording(recording.id(), false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void onlyOwnerCanUpdateConsent() {
        var recording = service.register(
                "Story", "Spanish", true, true, "committee1");

        assertThatThrownBy(() ->
                service.updateConsent(
                        recording.id(), false, false, "committee2"))
                .isInstanceOf(AccessDeniedException.class);

        var saved = repository.findById(recording.id()).orElseThrow();

        assertThat(saved.consentGranted()).isTrue();
        assertThat(saved.isPublic()).isTrue();
    }

    @Test
    void conflictingUpdate() {
        var recording = repository.save(Recording.register(
                "Story", "Spanish", true, true, "committee1"));

        var first = repository.findById(recording.id()).orElseThrow();
        var second = repository.findById(recording.id()).orElseThrow();

        repository.save(new Recording(
                first.id(), first.title(), first.language(),
                false, false, first.owner(), first.version()));

        assertThatThrownBy(() ->
                repository.save(new Recording(
                        second.id(), second.title(), second.language(),
                        true, false, second.owner(), second.version())))
                .isInstanceOf(OptimisticLockingFailureException.class);
    }
}