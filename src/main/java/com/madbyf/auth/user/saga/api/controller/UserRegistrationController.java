package com.madbyf.auth.user.saga.api.controller;

import com.madbyf.auth.shared.security.Policy;
import com.madbyf.auth.user.command.api.dto.UserRequest;
import com.madbyf.auth.user.query.api.dto.RegistrationStartedResponse;
import com.madbyf.auth.user.query.api.dto.UserRegistrationResponse;
import com.madbyf.auth.user.query.service.UserRegistrationQueryService;
import com.madbyf.auth.user.saga.domain.service.UserRegistrationService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** User registration process endpoints. */
@RestController
@RequestMapping("/api/{version}/user/registration")
public class UserRegistrationController {

    @Autowired(required = false)
    private UserRegistrationService registrationService;

    @Autowired(required = false)
    private UserRegistrationQueryService queryService;

    public UserRegistrationController() {}

    @Policy("registration:write")
    @PostMapping(version = "1.0")
    public ResponseEntity<RegistrationStartedResponse> start(
            @Valid @RequestBody UserRequest.StartRegistration request) {
        UUID processId = registrationService.start(
                request.accountId(),
                request.profileId(),
                request.username(),
                request.contactValue(),
                request.contactType(),
                request.addressKey(),
                request.geographicalUnitId(),
                request.line1(),
                request.line2(),
                request.postalCode(),
                request.city());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new RegistrationStartedResponse(processId));
    }

    @Policy("registration:read")
    @GetMapping(path = "/{processId}", version = "1.0")
    public ResponseEntity<UserRegistrationResponse> status(@PathVariable UUID processId) {
        return ResponseEntity.ofNullable(queryService.findById(processId));
    }
}
