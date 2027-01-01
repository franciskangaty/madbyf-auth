package com.madbyf.auth.user.query.model;

import com.madbyf.auth.shared.audit.AuditedEntity;
import com.madbyf.auth.user.saga.domain.event.UserRegistrationEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;

/** Read model of a user registration process. */
@Entity
@Table(name = "user_registration_view")
public class UserRegistrationView extends AuditedEntity {

    @Column(nullable = false)
    private UUID accountId;

    @Column(nullable = false)
    private String status;

    private String failedStep;
    private String failureReason;

    protected UserRegistrationView() {}

    private UserRegistrationView(UUID processId, UUID accountId) {
        super(processId);
        this.accountId = accountId;
        this.status = "RUNNING";
    }

    public static UserRegistrationView started(UUID processId, UUID accountId) {
        return new UserRegistrationView(processId, accountId);
    }

    public void stepFailed(UserRegistrationEvent.StepFailed event) {
        this.failedStep = event.step();
        this.failureReason = event.reason();
    }

    public void ended(UserRegistrationEvent.Ended event) {
        this.status = event.outcome();
    }

    public UUID getAccountId() {
        return accountId;
    }

    public String getStatus() {
        return status;
    }

    public String getFailedStep() {
        return failedStep;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
