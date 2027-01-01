package com.madbyf.auth.common.query.model;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import com.madbyf.auth.shared.audit.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

/** Read model of one username ownership link. */
@Entity
@Table(name = "username_view")
public class UsernameView extends AuditedEntity {

    @Column(nullable = false)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OwnerType ownerType;

    @Column(nullable = false)
    private UUID ownerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationState verificationState;

    private Instant expiresAt;

    protected UsernameView() {}

    private UsernameView(String username, OwnerType ownerType, UUID ownerId, VerificationState state, Instant expiresAt) {
        super(idFor(username, ownerType, ownerId));
        this.username = username;
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        this.verificationState = state;
        this.expiresAt = expiresAt;
    }

    public static UsernameView reserved(String username, OwnerType ownerType, UUID ownerId, Instant expiresAt) {
        return new UsernameView(
                username, ownerType, ownerId, VerificationState.PENDING_VERIFICATION, expiresAt);
    }

    public static UUID idFor(String username, OwnerType ownerType, UUID ownerId) {
        return UUID.nameUUIDFromBytes((username + ":" + ownerType + ":" + ownerId).getBytes(StandardCharsets.UTF_8));
    }

    public void assign() {
        this.verificationState = VerificationState.VERIFIED;
        this.expiresAt = null;
    }

    public void verify() {
        this.verificationState = VerificationState.VERIFIED;
        this.expiresAt = null;
    }

    public void release() {
        this.verificationState = VerificationState.RELEASED;
    }

    public String getUsername() {
        return username;
    }

    public OwnerType getOwnerType() {
        return ownerType;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public VerificationState getVerificationState() {
        return verificationState;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
