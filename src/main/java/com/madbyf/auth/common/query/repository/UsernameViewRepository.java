package com.madbyf.auth.common.query.repository;

import com.madbyf.auth.common.query.model.UsernameView;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsernameViewRepository extends JpaRepository<UsernameView, UUID> {

    List<UsernameView> findByUsernameOrderByOwnerTypeAscOwnerIdAsc(String username);

    List<UsernameView> findByOwnerTypeAndOwnerId(OwnerType ownerType, UUID ownerId);
}
