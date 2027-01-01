package com.madbyf.auth.common.query.model;

import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import com.madbyf.auth.shared.audit.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;

/** Read model of a geographical unit and its verification state. */
@Entity
@Table(name = "geographical_unit_view")
public class GeographicalUnitView extends AuditedEntity {

    private UUID parentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GeographicalUnitType type;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String countryCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationState verificationState;

    protected GeographicalUnitView() {}

    private GeographicalUnitView(
            UUID unitId,
            UUID parentId,
            GeographicalUnitType type,
            String code,
            String name,
            String countryCode) {
        super(unitId);
        this.parentId = parentId;
        this.type = type;
        this.code = code;
        this.name = name;
        this.countryCode = countryCode;
        this.verificationState = VerificationState.PENDING_VERIFICATION;
    }

    public static GeographicalUnitView created(
            UUID unitId,
            UUID parentId,
            GeographicalUnitType type,
            String code,
            String name,
            String countryCode) {
        return new GeographicalUnitView(unitId, parentId, type, code, name, countryCode);
    }

    public void verify() {
        this.verificationState = VerificationState.VERIFIED;
    }

    public void reject() {
        this.verificationState = VerificationState.REJECTED;
    }

    public void retire() {
        this.verificationState = VerificationState.RETIRED;
    }

    public UUID getParentId() {
        return parentId;
    }

    public GeographicalUnitType getType() {
        return type;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public VerificationState getVerificationState() {
        return verificationState;
    }
}
