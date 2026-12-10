package com.livingvoices.recordingservice.recording;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("recordings")
public class RecordingController {

    private final RecordingService service;

    public RecordingController(RecordingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Recording register(@Valid @RequestBody NewRecording request, @AuthenticationPrincipal Jwt jwt) {

        return service.register(request.title(), request.languageId(), request.recording(), request.consentGranted(), request.isPublic(), jwt.getClaimAsString("preferred_username"));
    }

    @GetMapping("{id}")
    Recording getRecording(@PathVariable long id, @AuthenticationPrincipal Jwt jwt) {

        boolean isCommittee =
            jwt.getClaimAsStringList("roles") != null
            && jwt.getClaimAsStringList("roles").contains("committee");

        return service.getRecording(id, isCommittee, jwt.getClaimAsString("preferred_username"));
    }

    @PutMapping("{id}/consent")
    Recording updateConsent(@PathVariable long id, @Valid @RequestBody UpdateConsent request, @AuthenticationPrincipal Jwt jwt) {

        return service.updateConsent(
                id, request.consentGranted(), request.isPublic(), jwt.getClaimAsString("preferred_username"));
    }
}