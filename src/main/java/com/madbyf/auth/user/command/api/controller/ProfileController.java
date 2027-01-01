package com.madbyf.auth.user.command.api.controller;

import com.madbyf.auth.shared.security.Policy;
import com.madbyf.auth.user.command.api.dto.UserRequest;
import com.madbyf.auth.user.command.api.service.ProfileCommandService;
import com.madbyf.auth.user.query.api.dto.ProfileResponse;
import com.madbyf.auth.user.query.service.ProfileQueryService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** User profile endpoints. Profile id is the external userId and a path variable. */
@RestController
@RequestMapping("/api/{version}/user/profile")
public class ProfileController {

    @Autowired(required = false)
    private ProfileQueryService queryService;

    @Autowired(required = false)
    private ProfileCommandService commandService;

    public ProfileController() {}

    @Policy("profile:read")
    @GetMapping(path = "/{userId}", version = "1.0")
    public ResponseEntity<ProfileResponse> find(@PathVariable UUID userId) {
        return ResponseEntity.ofNullable(queryService.findById(userId));
    }

    @Policy("profile:list")
    @GetMapping(version = "1.0")
    public ResponseEntity<List<ProfileResponse>> findByAccount(@RequestParam UUID accountId) {
        return ResponseEntity.ok(queryService.findByAccount(accountId));
    }

    @Policy("profile:write")
    @PostMapping(path = "/{userId}", version = "1.0")
    public ResponseEntity<Void> create(
            @PathVariable UUID userId, @Valid @RequestBody UserRequest.CreateProfile request) {
        commandService.create(userId, request.accountId(), request.displayName());
        return ResponseEntity.accepted().build();
    }

    @Policy("profile:write")
    @PutMapping(path = "/{userId}", version = "1.0")
    public ResponseEntity<Void> update(
            @PathVariable UUID userId, @Valid @RequestBody UserRequest.UpdateProfile request) {
        commandService.updateDetails(userId, request.displayName(), request.bio());
        return ResponseEntity.accepted().build();
    }

    @Policy("profile:write")
    @PostMapping(path = "/{userId}/suspend", version = "1.0")
    public ResponseEntity<Void> suspend(@PathVariable UUID userId) {
        commandService.suspend(userId);
        return ResponseEntity.accepted().build();
    }

    @Policy("profile:write")
    @PostMapping(path = "/{userId}/activate", version = "1.0")
    public ResponseEntity<Void> activate(@PathVariable UUID userId) {
        commandService.activate(userId);
        return ResponseEntity.accepted().build();
    }

    @Policy("profile:write")
    @PostMapping(path = "/{userId}/close", version = "1.0")
    public ResponseEntity<Void> close(@PathVariable UUID userId) {
        commandService.close(userId);
        return ResponseEntity.accepted().build();
    }
}
