package com.madbyf.auth.user.query.model;

import com.madbyf.auth.shared.audit.AuditedEntity;
import com.madbyf.auth.user.command.domain.event.ProfileEvent;
import com.madbyf.auth.user.utils.enums.ProfileStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;

/** Read model of a business profile; id equals the external userId. */
@Entity
@Table(name = "profile_view")
public class ProfileView extends AuditedEntity {

    @Column(nullable = false)
    private UUID accountId;

    private String displayName;
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileStatus status;

    @Column(name = "default_profile", nullable = false)
    private boolean defaultProfile;

    protected ProfileView() {}

    private ProfileView(UUID profileId, UUID accountId, String displayName) {
        super(profileId);
        this.accountId = accountId;
        this.displayName = displayName;
        this.status = ProfileStatus.ACTIVE;
    }

    public static ProfileView created(ProfileEvent.Created event) {
        return new ProfileView(event.profileId(), event.accountId(), event.displayName());
    }

    public void detailsUpdated(ProfileEvent.DetailsUpdated event) {
        this.displayName = event.displayName();
        this.bio = event.bio();
    }

    public void suspend() {
        this.status = ProfileStatus.SUSPENDED;
    }

    public void activate() {
        this.status = ProfileStatus.ACTIVE;
    }

    public void close() {
        this.status = ProfileStatus.CLOSED;
    }

    public void markDefault(boolean defaultProfile) {
        this.defaultProfile = defaultProfile;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBio() {
        return bio;
    }

    public ProfileStatus getStatus() {
        return status;
    }

    public boolean isDefaultProfile() {
        return defaultProfile;
    }
}
