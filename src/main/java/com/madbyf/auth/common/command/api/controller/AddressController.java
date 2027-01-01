package com.madbyf.auth.common.command.api.controller;

import com.madbyf.auth.common.command.api.dto.CommonRequest;
import com.madbyf.auth.common.command.api.service.AddressCommandService;
import com.madbyf.auth.common.query.api.dto.AddressResponse;
import com.madbyf.auth.common.query.service.AddressQueryService;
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

/** Independent address resource endpoints. */
@RestController
@RequestMapping("/api/{version}/address")
public class AddressController {

    @Autowired(required = false)
    private AddressQueryService queryService;

    @Autowired(required = false)
    private AddressCommandService commandService;

    public AddressController() {}

    @Policy("address:read")
    @GetMapping(path = "/{addressKey}", version = "1.0")
    public ResponseEntity<List<AddressResponse>> find(@PathVariable String addressKey) {
        return ResponseEntity.ok(queryService.findByAddressKey(addressKey));
    }

    @Policy("address:read")
    @GetMapping(version = "1.0")
    public ResponseEntity<List<AddressResponse>> findByOwner(
            @RequestParam OwnerType ownerType, @RequestParam UUID ownerId) {
        return ResponseEntity.ok(queryService.findByOwner(ownerType, ownerId));
    }

    @Policy("address:write")
    @PostMapping(version = "1.0")
    public ResponseEntity<Void> add(@Valid @RequestBody CommonRequest.AddAddress request) {
        commandService.add(
                request.ownerType(),
                request.ownerId(),
                request.geographicalUnitId(),
                request.line1(),
                request.line2(),
                request.postalCode(),
                request.city());
        return ResponseEntity.accepted().build();
    }

    @Policy("address:write")
    @PostMapping(path = "/{addressKey}/verify", version = "1.0")
    public ResponseEntity<Void> verify(
            @PathVariable String addressKey, @Valid @RequestBody CommonRequest.Owner request) {
        commandService.verify(addressKey, request.ownerType(), request.ownerId());
        return ResponseEntity.accepted().build();
    }

    @Policy("address:write")
    @PostMapping(path = "/{addressKey}/remove", version = "1.0")
    public ResponseEntity<Void> remove(
            @PathVariable String addressKey, @Valid @RequestBody CommonRequest.Owner request) {
        commandService.remove(addressKey, request.ownerType(), request.ownerId());
        return ResponseEntity.accepted().build();
    }
}
