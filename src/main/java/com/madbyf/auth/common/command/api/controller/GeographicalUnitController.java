package com.madbyf.auth.common.command.api.controller;

import com.madbyf.auth.common.command.api.dto.CommonRequest;
import com.madbyf.auth.common.command.api.service.GeographicalUnitCommandService;
import com.madbyf.auth.common.query.api.dto.GeographicalUnitResponse;
import com.madbyf.auth.common.query.service.GeographicalUnitQueryService;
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

/** Independent geographical unit resource endpoints. */
@RestController
@RequestMapping("/api/{version}/geographical-unit")
public class GeographicalUnitController {

    @Autowired(required = false)
    private GeographicalUnitQueryService queryService;

    @Autowired(required = false)
    private GeographicalUnitCommandService commandService;

    public GeographicalUnitController() {}

    @Policy("geographical-unit:read")
    @GetMapping(path = "/{unitId}", version = "1.0")
    public ResponseEntity<GeographicalUnitResponse> find(@PathVariable UUID unitId) {
        return ResponseEntity.ofNullable(queryService.findById(unitId));
    }

    @Policy("geographical-unit:read")
    @GetMapping(version = "1.0")
    public ResponseEntity<List<GeographicalUnitResponse>> children(@RequestParam UUID parentId) {
        return ResponseEntity.ok(queryService.findChildren(parentId));
    }

    @Policy("geographical-unit:write")
    @PostMapping(path = "/{unitId}", version = "1.0")
    public ResponseEntity<Void> create(
            @PathVariable UUID unitId,
            @Valid @RequestBody CommonRequest.CreateGeographicalUnit request) {
        commandService.create(
                unitId,
                request.parentId(),
                request.type(),
                request.code(),
                request.name(),
                request.countryCode());
        return ResponseEntity.accepted().build();
    }

    @Policy("geographical-unit:write")
    @PostMapping(path = "/{unitId}/verify", version = "1.0")
    public ResponseEntity<Void> verify(@PathVariable UUID unitId) {
        commandService.verify(unitId);
        return ResponseEntity.accepted().build();
    }

    @Policy("geographical-unit:write")
    @PostMapping(path = "/{unitId}/reject", version = "1.0")
    public ResponseEntity<Void> reject(
            @PathVariable UUID unitId, @Valid @RequestBody CommonRequest.Reject request) {
        commandService.reject(unitId, request.reason());
        return ResponseEntity.accepted().build();
    }

    @Policy("geographical-unit:write")
    @PostMapping(path = "/{unitId}/retire", version = "1.0")
    public ResponseEntity<Void> retire(@PathVariable UUID unitId) {
        commandService.retire(unitId);
        return ResponseEntity.accepted().build();
    }
}
