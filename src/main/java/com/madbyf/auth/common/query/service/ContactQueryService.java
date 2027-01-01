package com.madbyf.auth.common.query.service;

import com.madbyf.auth.common.query.api.dto.ContactResponse;
import com.madbyf.auth.common.query.model.ContactView;
import com.madbyf.auth.common.query.repository.ContactViewRepository;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ContactQueryService {

    private final ContactViewRepository repository;

    public ContactQueryService(ContactViewRepository repository) {
        this.repository = repository;
    }

    public List<ContactResponse> findByValue(String value) {
        return repository.findByContactValueOrderByOwnerTypeAscOwnerIdAsc(value).stream()
                .map(ContactQueryService::toResponse)
                .toList();
    }

    public List<ContactResponse> findByOwner(OwnerType ownerType, UUID ownerId) {
        return repository.findByOwnerTypeAndOwnerId(ownerType, ownerId).stream()
                .map(ContactQueryService::toResponse)
                .toList();
    }

    private static ContactResponse toResponse(ContactView view) {
        return new ContactResponse(
                view.getContactValue(),
                view.getContactType(),
                view.getOwnerType(),
                view.getOwnerId(),
                view.getVerificationState());
    }
}
