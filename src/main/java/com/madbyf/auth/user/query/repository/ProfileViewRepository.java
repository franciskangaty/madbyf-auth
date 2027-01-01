package com.madbyf.auth.user.query.repository;

import com.madbyf.auth.user.query.model.ProfileView;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileViewRepository extends JpaRepository<ProfileView, UUID> {

    List<ProfileView> findByAccountId(UUID accountId);
}
