package com.madbyf.auth.common.query.repository;

import com.madbyf.auth.common.query.model.GeographicalUnitView;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeographicalUnitViewRepository extends JpaRepository<GeographicalUnitView, UUID> {

    List<GeographicalUnitView> findByParentId(UUID parentId);
}
