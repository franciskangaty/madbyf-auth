package com.madbyf.auth.common.command.api.controller;

import com.madbyf.auth.common.command.api.dto.CommonRequest;
import com.madbyf.auth.common.command.api.service.ContactCommandService;
import com.madbyf.auth.common.query.api.dto.ContactResponse;
import com.madbyf.auth.common.query.service.ContactQueryService;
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

/** Independent contact resource endpoints. */
@RestController
@RequestMapping("/api/{version}/contact")
public class ContactController {

    @Autowired(required = false)
    private ContactQueryService queryService;

    @Autowired(required = false)
    private ContactCommandService commandService;

    public ContactController() {}

    @Policy("contact:read")
    @GetMapping(path = "/{value}", version = "1.0")
    public ResponseEntity<List<ContactResponse>> find(@PathVariable String value) {
        return ResponseEntity.ok(queryService.findByValue(value));
    }

    @Policy("contact:read")
    @GetMapping(version = "1.0")
    public ResponseEntity<List<ContactResponse>> findByOwner(
            @RequestParam OwnerType ownerType, @RequestParam UUID ownerId) {
        return ResponseEntity.ok(queryService.findByOwner(ownerType, ownerId));
    }

    @Policy("contact:write")
    @PostMapping(path = "/{value}/reserve", version = "1.0")
    public ResponseEntity<Void> reserve(
            @PathVariable String value, @Valid @RequestBody CommonRequest.ReserveContact request) {
        commandService.reserve(
                value, request.contactType(), request.ownerType(), request.ownerId(), request.expiresAt());
        return ResponseEntity.accepted().build();
    }

    @Policy("contact:write")
    @PostMapping(path = "/{value}/verify", version = "1.0")
    public ResponseEntity<Void> verify(
            @PathVariable String value, @Valid @RequestBody CommonRequest.Owner request) {
        commandService.verify(value, request.ownerType(), request.ownerId());
        return ResponseEntity.accepted().build();
    }

    @Policy("contact:write")
    @PostMapping(path = "/{value}/release", version = "1.0")
    public ResponseEntity<Void> release(
            @PathVariable String value, @Valid @RequestBody CommonRequest.Owner request) {
        commandService.release(value, request.ownerType(), request.ownerId());
        return ResponseEntity.accepted().build();
    }

    @Policy("contact:write")
    @PostMapping(path = "/{value}/expire", version = "1.0")
    public ResponseEntity<Void> expire(
            @PathVariable String value, @Valid @RequestBody CommonRequest.Expire request) {
        commandService.expire(value, request.deadline());
        return ResponseEntity.accepted().build();
    }
}
