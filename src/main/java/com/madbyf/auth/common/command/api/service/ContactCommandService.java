package com.madbyf.auth.common.command.api.service;

import com.madbyf.auth.common.command.api.command.ContactCommand;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.utils.service.ContactNormalizer;
import java.time.Instant;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

@Service
public class ContactCommandService {

    private final CommandGateway commandGateway;
    private final ContactNormalizer normalizer;

    public ContactCommandService(CommandGateway commandGateway, ContactNormalizer normalizer) {
        this.commandGateway = commandGateway;
        this.normalizer = normalizer;
    }

    public void reserve(String value, String contactType, OwnerType ownerType, UUID ownerId, Instant expiresAt) {
        commandGateway.sendAndWait(new ContactCommand.Reserve(
                normalizer.normalize(value), contactType, ownerType, ownerId, expiresAt));
    }

    public void verify(String value, OwnerType ownerType, UUID ownerId) {
        commandGateway.sendAndWait(
                new ContactCommand.Verify(normalizer.normalize(value), ownerType, ownerId));
    }

    public void release(String value, OwnerType ownerType, UUID ownerId) {
        commandGateway.sendAndWait(
                new ContactCommand.Release(normalizer.normalize(value), ownerType, ownerId));
    }

    public void expire(String value, Instant deadline) {
        commandGateway.sendAndWait(new ContactCommand.Expire(normalizer.normalize(value), deadline));
    }
}
