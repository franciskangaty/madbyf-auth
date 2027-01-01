package com.madbyf.auth.user.query.service;

import com.madbyf.auth.user.query.api.dto.UserRegistrationResponse;
import com.madbyf.auth.user.query.model.UserRegistrationView;
import com.madbyf.auth.user.query.repository.UserRegistrationViewRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserRegistrationQueryService {

    private final UserRegistrationViewRepository repository;

    public UserRegistrationQueryService(UserRegistrationViewRepository repository) {
        this.repository = repository;
    }

    public UserRegistrationResponse findById(UUID processId) {
        return repository.findById(processId).map(UserRegistrationQueryService::toResponse).orElse(null);
    }

    private static UserRegistrationResponse toResponse(UserRegistrationView view) {
        return new UserRegistrationResponse(
                view.getId(), view.getAccountId(), view.getStatus(), view.getFailedStep(), view.getFailureReason());
    }
}
