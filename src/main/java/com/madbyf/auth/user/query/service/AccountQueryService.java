package com.madbyf.auth.user.query.service;

import com.madbyf.auth.user.query.api.dto.AccountResponse;
import com.madbyf.auth.user.query.model.AccountView;
import com.madbyf.auth.user.query.repository.AccountViewRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AccountQueryService {

    private final AccountViewRepository repository;

    public AccountQueryService(AccountViewRepository repository) {
        this.repository = repository;
    }

    public AccountResponse findById(UUID accountId) {
        return repository.findById(accountId).map(AccountQueryService::toResponse).orElse(null);
    }

    public List<AccountResponse> findAll() {
        return repository.findAll().stream().map(AccountQueryService::toResponse).toList();
    }

    private static AccountResponse toResponse(AccountView view) {
        return new AccountResponse(
                view.getId(),
                view.getStatus(),
                view.getDefaultProfileId(),
                view.getDefaultUsername(),
                view.getDefaultContact(),
                view.getDefaultAddress());
    }
}
