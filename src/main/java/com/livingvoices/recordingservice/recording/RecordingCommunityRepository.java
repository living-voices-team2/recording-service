package com.livingvoices.recordingservice.recording;

import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface RecordingCommunityRepository
    extends CrudRepository<RecordingCommunity, Long> {

    List<RecordingCommunity> findByRecordingIdAndStatus(
        Long recordingId, String status);
}