package com.livingvoices.recordingservice.recording;

public class RecordingAccess {

    public static boolean canAccess(
            boolean consentGranted,
            boolean isPublic,
            boolean isCommittee) {

        return consentGranted && (isPublic || isCommittee);
    }
}