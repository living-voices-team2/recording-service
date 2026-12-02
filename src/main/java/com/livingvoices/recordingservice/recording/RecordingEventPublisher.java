package com.livingvoices.recordingservice.recording;

import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
class RecordingEventPublisher {

    private final StreamBridge streamBridge;

    RecordingEventPublisher(StreamBridge streamBridge) { this.streamBridge = streamBridge; }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(RecordingRegistered event) {
        streamBridge.send("recordingRegistered-out-0", event);
    }
}