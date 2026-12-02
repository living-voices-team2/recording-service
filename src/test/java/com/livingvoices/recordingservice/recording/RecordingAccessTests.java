package com.livingvoices.recordingservice.recording;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecordingAccessTests {

    @Test
    void accessDecision() {
        assertThat(RecordingAccess.canAccess(true, true, true)).isTrue();
        assertThat(RecordingAccess.canAccess(true, true, false)).isTrue();
        assertThat(RecordingAccess.canAccess(true, false, true)).isTrue();
        assertThat(RecordingAccess.canAccess(true, false, false)).isFalse();

        assertThat(RecordingAccess.canAccess(false, true, true)).isFalse();
        assertThat(RecordingAccess.canAccess(false, true, false)).isFalse();
        assertThat(RecordingAccess.canAccess(false, false, true)).isFalse();
        assertThat(RecordingAccess.canAccess(false, false, false)).isFalse();
    }
}