package com.livingvoices.recordingservice.recording;

import org.springframework.data.repository.CrudRepository;

public interface CommunityUserRepository
        extends CrudRepository<CommunityUser, Long> {

    boolean existsByCommunityIdAndUsername(
        Long communityId, String username);
}