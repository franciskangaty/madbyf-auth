package com.madbyf.auth.user.query.model;

import com.madbyf.auth.shared.audit.AuditedEntity;
import com.madbyf.auth.user.command.domain.event.AccountEvent;
import com.madbyf.auth.user.utils.enums.AccountStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;

/** Read model of the security-critical account aggregate. */
@Entity
@Table(name = "account_view")
public class AccountView extends AuditedEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    private UUID defaultProfileId;
    private String defaultUsername;
    private String defaultContact;
    private String defaultAddress;

    protected AccountView() {}

    private AccountView(UUID accountId) {
        super(accountId);
        this.status = AccountStatus.ACTIVE;
    }

    public static AccountView registered(UUID accountId) {
        return new AccountView(accountId);
    }

    public void defaultProfileChanged(AccountEvent.DefaultProfileChanged event) {
        this.defaultProfileId = event.profileId();
    }

    public void defaultUsernameChanged(AccountEvent.DefaultUsernameChanged event) {
        this.defaultUsername = event.username();
    }

    public void defaultContactChanged(AccountEvent.DefaultContactChanged event) {
        this.defaultContact = event.contactValue();
    }

    public void defaultAddressChanged(AccountEvent.DefaultAddressChanged event) {
        this.defaultAddress = event.addressKey();
    }

    public void suspend() {
        this.status = AccountStatus.SUSPENDED;
    }

    public void activate() {
        this.status = AccountStatus.ACTIVE;
    }

    public void close() {
        this.status = AccountStatus.CLOSED;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public UUID getDefaultProfileId() {
        return defaultProfileId;
    }

    public String getDefaultUsername() {
        return defaultUsername;
    }

    public String getDefaultContact() {
        return defaultContact;
    }

    public String getDefaultAddress() {
        return defaultAddress;
    }
}
