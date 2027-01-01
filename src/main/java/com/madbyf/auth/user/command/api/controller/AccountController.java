package com.madbyf.auth.user.command.api.controller;

import com.madbyf.auth.shared.security.Policy;
import com.madbyf.auth.user.command.api.dto.UserRequest;
import com.madbyf.auth.user.command.api.service.AccountCommandService;
import com.madbyf.auth.user.query.api.dto.AccountResponse;
import com.madbyf.auth.user.query.service.AccountQueryService;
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
import org.springframework.web.bind.annotation.RestController;

/** User account endpoints. Account id is a path variable. */
@RestController
@RequestMapping("/api/{version}/user/account")
public class AccountController {

    @Autowired(required = false)
    private AccountQueryService queryService;

    @Autowired(required = false)
    private AccountCommandService commandService;

    public AccountController() {}

    @Policy("account:read")
    @GetMapping(path = "/{accountId}", version = "1.0")
    public ResponseEntity<AccountResponse> find(@PathVariable UUID accountId) {
        return ResponseEntity.ofNullable(queryService.findById(accountId));
    }

    @Policy("account:list")
    @GetMapping(version = "1.0")
    public ResponseEntity<List<AccountResponse>> findAll() {
        return ResponseEntity.ok(queryService.findAll());
    }

    @Policy("account:write")
    @PostMapping(path = "/{accountId}", version = "1.0")
    public ResponseEntity<Void> register(@PathVariable UUID accountId) {
        commandService.register(accountId);
        return ResponseEntity.accepted().build();
    }

    @Policy("account:write")
    @PutMapping(path = "/{accountId}/default-profile", version = "1.0")
    public ResponseEntity<Void> defaultProfile(
            @PathVariable UUID accountId, @Valid @RequestBody UserRequest.DefaultProfile request) {
        commandService.setDefaultProfile(accountId, request.profileId());
        return ResponseEntity.accepted().build();
    }

    @Policy("account:write")
    @PutMapping(path = "/{accountId}/default-username", version = "1.0")
    public ResponseEntity<Void> defaultUsername(
            @PathVariable UUID accountId, @Valid @RequestBody UserRequest.DefaultUsername request) {
        commandService.setDefaultUsername(accountId, request.username());
        return ResponseEntity.accepted().build();
    }

    @Policy("account:write")
    @PutMapping(path = "/{accountId}/default-contact", version = "1.0")
    public ResponseEntity<Void> defaultContact(
            @PathVariable UUID accountId, @Valid @RequestBody UserRequest.DefaultContact request) {
        commandService.setDefaultContact(accountId, request.contactValue());
        return ResponseEntity.accepted().build();
    }

    @Policy("account:write")
    @PutMapping(path = "/{accountId}/default-address", version = "1.0")
    public ResponseEntity<Void> defaultAddress(
            @PathVariable UUID accountId, @Valid @RequestBody UserRequest.DefaultAddress request) {
        commandService.setDefaultAddress(accountId, request.addressKey());
        return ResponseEntity.accepted().build();
    }

    @Policy("account:write")
    @PostMapping(path = "/{accountId}/suspend", version = "1.0")
    public ResponseEntity<Void> suspend(@PathVariable UUID accountId, @RequestBody UserRequest.UpdateProfile request) {
        commandService.suspend(accountId, request.displayName());
        return ResponseEntity.accepted().build();
    }

    @Policy("account:write")
    @PostMapping(path = "/{accountId}/activate", version = "1.0")
    public ResponseEntity<Void> activate(@PathVariable UUID accountId) {
        commandService.activate(accountId);
        return ResponseEntity.accepted().build();
    }

    @Policy("account:write")
    @PostMapping(path = "/{accountId}/close", version = "1.0")
    public ResponseEntity<Void> close(@PathVariable UUID accountId) {
        commandService.close(accountId);
        return ResponseEntity.accepted().build();
    }
}
