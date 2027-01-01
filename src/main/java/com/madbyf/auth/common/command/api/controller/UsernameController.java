package com.madbyf.auth.common.command.api.controller;

import com.madbyf.auth.common.command.api.dto.CommonRequest;
import com.madbyf.auth.common.command.api.service.UsernameCommandService;
import com.madbyf.auth.common.query.api.dto.UsernameResponse;
import com.madbyf.auth.common.query.service.UsernameQueryService;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.shared.security.Policy;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Independent username resource endpoints. */
@RestController
@RequestMapping("/api/{version}/username")
public class UsernameController {

    @Autowired(required = false)
    private UsernameQueryService queryService;

    @Autowired(required = false)
    private UsernameCommandService commandService;

    public UsernameController() {}

    @Policy("username:read")
    @GetMapping(path = "/{username}", version = "1.0")
    public ResponseEntity<List<UsernameResponse>> find(@PathVariable String username) {
        return ResponseEntity.ok(queryService.findByUsername(username));
    }

    @Policy("username:read")
    @GetMapping(version = "1.0")
    public ResponseEntity<List<UsernameResponse>> findByOwner(
            @RequestParam OwnerType ownerType, @RequestParam UUID ownerId) {
        return ResponseEntity.ok(queryService.findByOwner(ownerType, ownerId));
    }

    @Policy("username:write")
    @PostMapping(path = "/{username}/reserve", version = "1.0")
    public ResponseEntity<Void> reserve(
            @PathVariable String username, @Valid @RequestBody CommonRequest.ReserveUsername request) {
        commandService.reserve(username, request.ownerType(), request.ownerId(), request.expiresAt());
        return ResponseEntity.accepted().build();
    }

    @Policy("username:write")
    @PostMapping(path = "/{username}/assign", version = "1.0")
    public ResponseEntity<Void> assign(
            @PathVariable String username, @Valid @RequestBody CommonRequest.Owner request) {
        commandService.assign(username, request.ownerType(), request.ownerId());
        return ResponseEntity.accepted().build();
    }

    @Policy("username:write")
    @PostMapping(path = "/{username}/verify", version = "1.0")
    public ResponseEntity<Void> verify(
            @PathVariable String username, @Valid @RequestBody CommonRequest.Owner request) {
        commandService.verify(username, request.ownerType(), request.ownerId());
        return ResponseEntity.accepted().build();
    }

    @Policy("username:write")
    @PostMapping(path = "/{username}/release", version = "1.0")
    public ResponseEntity<Void> release(
            @PathVariable String username, @Valid @RequestBody CommonRequest.Owner request) {
        commandService.release(username, request.ownerType(), request.ownerId());
        return ResponseEntity.accepted().build();
    }

    @Policy("username:write")
    @PostMapping(path = "/{username}/expire", version = "1.0")
    public ResponseEntity<Void> expire(
            @PathVariable String username, @Valid @RequestBody CommonRequest.Expire request) {
        commandService.expire(username, request.deadline());
        return ResponseEntity.accepted().build();
    }
}
