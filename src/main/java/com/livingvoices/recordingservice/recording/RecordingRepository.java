package com.livingvoices.recordingservice.recording;

import org.springframework.data.repository.CrudRepository;

public interface RecordingRepository
        extends CrudRepository<Recording, Long> {
}