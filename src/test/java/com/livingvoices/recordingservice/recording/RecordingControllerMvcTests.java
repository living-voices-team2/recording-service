package com.livingvoices.recordingservice.recording;

import com.livingvoices.recordingservice.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecordingController.class)
@Import(SecurityConfig.class)
class RecordingControllerMvcTests {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    RecordingService service;

    @MockitoBean
    JwtDecoder jwtDecoder;

    private final String recording = """
        {
            "title": "Story",
            "languageId": "1",
            "recording": "SGVsbG8=",
            "consentGranted": true,
            "isPublic": true
        }
        """;

    private final String consent = """
        {
            "consentGranted": false,
            "isPublic": false
        }
        """;

    @Test
    void whenRegisterRecordingThen201() throws Exception {
        mockMvc.perform(post("/recordings")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_committee")))
                .contentType("application/json")
                .content(recording))
                .andExpect(status().isCreated());
    }

    @Test
    void whenGetRecordingThen200() throws Exception {
        when(service.getRecording(1L, false, "learner1"))
            .thenReturn(new Recording(
                1L, "Story", 1L, new byte[]{1, 2, 3},
                true, true, "committee1", 1));

        mockMvc.perform(get("/recordings/1")
            .with(jwt()
                .jwt(j -> j.claim("preferred_username", "learner1"))
                .authorities(new SimpleGrantedAuthority("ROLE_learner"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void whenInvalidRecordingThen400() throws Exception {
        mockMvc.perform(post("/recordings")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_committee")))
                .contentType("application/json")
                .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void whenNotAuthenticatedThen401() throws Exception {
        mockMvc.perform(get("/recordings/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void whenLearnerRegistersThen403() throws Exception {
        mockMvc.perform(post("/recordings")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_learner")))
                .contentType("application/json")
                .content(recording))
                .andExpect(status().isForbidden());
    }

    @Test
    void whenRecordingNotFoundThen404() throws Exception {
        when(service.getRecording(999L, false, "learner1"))
            .thenThrow(new RecordingNotFoundException(999L));

        mockMvc.perform(get("/recordings/999")
            .with(jwt()
                .jwt(j -> j.claim("preferred_username", "learner1"))
                .authorities(new SimpleGrantedAuthority("ROLE_learner"))))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void whenUpdateConsentThen200() throws Exception {
        mockMvc.perform(put("/recordings/1/consent")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_committee")))
                .contentType("application/json")
                .content(consent))
                .andExpect(status().isOk());
    }

    @Test
    void whenConflictingUpdateThen409() throws Exception {
        when(service.updateConsent(1L, false, false, "committee1"))
                .thenThrow(new OptimisticLockingFailureException("Conflict"));

        mockMvc.perform(put("/recordings/1/consent")
                .with(jwt()
                        .jwt(j -> j.claim("preferred_username", "committee1"))
                        .authorities(new SimpleGrantedAuthority("ROLE_committee")))
                .contentType("application/json")
                .content(consent))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}