package com.madbyf.auth.common.query.repository;

import com.madbyf.auth.common.query.model.ContactView;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactViewRepository extends JpaRepository<ContactView, UUID> {

    List<ContactView> findByContactValueOrderByOwnerTypeAscOwnerIdAsc(String contactValue);

    List<ContactView> findByOwnerTypeAndOwnerId(OwnerType ownerType, UUID ownerId);
}
