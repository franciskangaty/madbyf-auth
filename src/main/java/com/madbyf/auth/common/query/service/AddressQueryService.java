package com.madbyf.auth.common.query.service;

import com.madbyf.auth.common.query.api.dto.AddressResponse;
import com.madbyf.auth.common.query.model.AddressView;
import com.madbyf.auth.common.query.repository.AddressViewRepository;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AddressQueryService {

    private final AddressViewRepository repository;

    public AddressQueryService(AddressViewRepository repository) {
        this.repository = repository;
    }

    public List<AddressResponse> findByAddressKey(String addressKey) {
        return repository.findByAddressKeyOrderByOwnerTypeAscOwnerIdAsc(addressKey).stream()
                .map(AddressQueryService::toResponse)
                .toList();
    }

    public List<AddressResponse> findByOwner(OwnerType ownerType, UUID ownerId) {
        return repository.findByOwnerTypeAndOwnerId(ownerType, ownerId).stream()
                .map(AddressQueryService::toResponse)
                .toList();
    }

    private static AddressResponse toResponse(AddressView view) {
        return new AddressResponse(
                view.getAddressKey(),
                view.getOwnerType(),
                view.getOwnerId(),
                view.getGeographicalUnitId(),
                view.getLine1(),
                view.getLine2(),
                view.getPostalCode(),
                view.getCity(),
                view.getVerificationState());
    }
}
