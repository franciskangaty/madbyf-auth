package com.madbyf.auth.user.query.service;

import com.madbyf.auth.user.query.api.dto.ProfileResponse;
import com.madbyf.auth.user.query.model.ProfileView;
import com.madbyf.auth.user.query.repository.ProfileViewRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProfileQueryService {

    private final ProfileViewRepository repository;

    public ProfileQueryService(ProfileViewRepository repository) {
        this.repository = repository;
    }

    public ProfileResponse findById(UUID userId) {
        return repository.findById(userId).map(ProfileQueryService::toResponse).orElse(null);
    }

    public List<ProfileResponse> findByAccount(UUID accountId) {
        return repository.findByAccountId(accountId).stream()
                .map(ProfileQueryService::toResponse)
                .toList();
    }

    private static ProfileResponse toResponse(ProfileView view) {
        return new ProfileResponse(
                view.getId(),
                view.getAccountId(),
                view.getDisplayName(),
                view.getBio(),
                view.getStatus(),
                view.isDefaultProfile());
    }
}
