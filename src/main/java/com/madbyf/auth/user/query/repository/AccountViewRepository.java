package com.madbyf.auth.user.query.repository;

import com.madbyf.auth.user.query.model.AccountView;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountViewRepository extends JpaRepository<AccountView, UUID> {}
