package com.madbyf.auth.common.query.service;

import com.madbyf.auth.common.query.api.dto.UsernameResponse;
import com.madbyf.auth.common.query.model.UsernameView;
import com.madbyf.auth.common.query.repository.UsernameViewRepository;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsernameQueryService {

    private final UsernameViewRepository repository;

    public UsernameQueryService(UsernameViewRepository repository) {
        this.repository = repository;
    }

    public List<UsernameResponse> findByUsername(String username) {
        return repository.findByUsernameOrderByOwnerTypeAscOwnerIdAsc(username).stream()
                .map(UsernameQueryService::toResponse)
                .toList();
    }

    public List<UsernameResponse> findByOwner(OwnerType ownerType, UUID ownerId) {
        return repository.findByOwnerTypeAndOwnerId(ownerType, ownerId).stream()
                .map(UsernameQueryService::toResponse)
                .toList();
    }

    private static UsernameResponse toResponse(UsernameView view) {
        return new UsernameResponse(
                view.getUsername(), view.getOwnerType(), view.getOwnerId(), view.getVerificationState());
    }
}
