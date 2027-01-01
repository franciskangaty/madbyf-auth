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
import java.util.UUID;

/** Read model of one address ownership link. */
@Entity
@Table(name = "address_view")
public class AddressView extends AuditedEntity {

    @Column(nullable = false)
    private String addressKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OwnerType ownerType;

    @Column(nullable = false)
    private UUID ownerId;

    @Column(nullable = false)
    private UUID geographicalUnitId;

    private String line1;
    private String line2;
    private String postalCode;
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationState verificationState;

    protected AddressView() {}

    private AddressView(
            String addressKey,
            OwnerType ownerType,
            UUID ownerId,
            UUID geographicalUnitId,
            String line1,
            String line2,
            String postalCode,
            String city) {
        super(idFor(addressKey, ownerType, ownerId));
        this.addressKey = addressKey;
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        this.geographicalUnitId = geographicalUnitId;
        this.line1 = line1;
        this.line2 = line2;
        this.postalCode = postalCode;
        this.city = city;
        this.verificationState = VerificationState.PENDING_VERIFICATION;
    }

    public static AddressView added(
            String addressKey,
            OwnerType ownerType,
            UUID ownerId,
            UUID geographicalUnitId,
            String line1,
            String line2,
            String postalCode,
            String city) {
        return new AddressView(addressKey, ownerType, ownerId, geographicalUnitId, line1, line2, postalCode, city);
    }

    public static UUID idFor(String addressKey, OwnerType ownerType, UUID ownerId) {
        return UUID.nameUUIDFromBytes(
                (addressKey + ":" + ownerType + ":" + ownerId).getBytes(StandardCharsets.UTF_8));
    }

    public void verify() {
        this.verificationState = VerificationState.VERIFIED;
    }

    public void remove() {
        this.verificationState = VerificationState.RELEASED;
    }

    public String getAddressKey() {
        return addressKey;
    }

    public OwnerType getOwnerType() {
        return ownerType;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public UUID getGeographicalUnitId() {
        return geographicalUnitId;
    }

    public String getLine1() {
        return line1;
    }

    public String getLine2() {
        return line2;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCity() {
        return city;
    }

    public VerificationState getVerificationState() {
        return verificationState;
    }
}
