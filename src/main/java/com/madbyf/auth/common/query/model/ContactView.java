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

/** Read model of one contact ownership link. */
@Entity
@Table(name = "contact_view")
public class ContactView extends AuditedEntity {

    @Column(nullable = false)
    private String contactValue;

    @Column(nullable = false)
    private String contactType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OwnerType ownerType;

    @Column(nullable = false)
    private UUID ownerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationState verificationState;

    private Instant expiresAt;

    protected ContactView() {}

    private ContactView(
            String contactValue,
            String contactType,
            OwnerType ownerType,
            UUID ownerId,
            VerificationState state,
            Instant expiresAt) {
        super(idFor(contactValue, ownerType, ownerId));
        this.contactValue = contactValue;
        this.contactType = contactType;
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        this.verificationState = state;
        this.expiresAt = expiresAt;
    }

    public static ContactView reserved(
            String contactValue, String contactType, OwnerType ownerType, UUID ownerId, Instant expiresAt) {
        return new ContactView(
                contactValue, contactType, ownerType, ownerId, VerificationState.PENDING_VERIFICATION, expiresAt);
    }

    public static UUID idFor(String contactValue, OwnerType ownerType, UUID ownerId) {
        return UUID.nameUUIDFromBytes(
                (contactValue + ":" + ownerType + ":" + ownerId).getBytes(StandardCharsets.UTF_8));
    }

    public void verify() {
        this.verificationState = VerificationState.VERIFIED;
        this.expiresAt = null;
    }

    public void release() {
        this.verificationState = VerificationState.RELEASED;
    }

    public String getContactValue() {
        return contactValue;
    }

    public String getContactType() {
        return contactType;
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
