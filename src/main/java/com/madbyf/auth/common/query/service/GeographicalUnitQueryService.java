package com.madbyf.auth.common.query.service;

import com.madbyf.auth.common.query.api.dto.GeographicalUnitResponse;
import com.madbyf.auth.common.query.model.GeographicalUnitView;
import com.madbyf.auth.common.query.repository.GeographicalUnitViewRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GeographicalUnitQueryService {

    private final GeographicalUnitViewRepository repository;

    public GeographicalUnitQueryService(GeographicalUnitViewRepository repository) {
        this.repository = repository;
    }

    public GeographicalUnitResponse findById(UUID unitId) {
        return repository.findById(unitId).map(GeographicalUnitQueryService::toResponse).orElse(null);
    }

    public List<GeographicalUnitResponse> findChildren(UUID parentId) {
        return repository.findByParentId(parentId).stream()
                .map(GeographicalUnitQueryService::toResponse)
                .toList();
    }

    private static GeographicalUnitResponse toResponse(GeographicalUnitView view) {
        return new GeographicalUnitResponse(
                view.getId(),
                view.getParentId(),
                view.getType(),
                view.getCode(),
                view.getName(),
                view.getCountryCode(),
                view.getVerificationState());
    }
}
