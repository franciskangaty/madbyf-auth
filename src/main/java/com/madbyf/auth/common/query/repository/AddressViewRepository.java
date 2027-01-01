package com.madbyf.auth.common.query.repository;

import com.madbyf.auth.common.query.model.AddressView;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressViewRepository extends JpaRepository<AddressView, UUID> {

    List<AddressView> findByAddressKeyOrderByOwnerTypeAscOwnerIdAsc(String addressKey);

    List<AddressView> findByOwnerTypeAndOwnerId(OwnerType ownerType, UUID ownerId);
}
