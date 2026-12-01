package com.livingvoices.recordingservice.recording;

public class RecordingNotFoundException extends RuntimeException {

    public RecordingNotFoundException(long id) {
        super("Recording with ID " + id + " was not found.");
    }
}