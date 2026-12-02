package com.rentease.repository;

import com.rentease.entity.RentalRequest;
import com.rentease.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {

    List<RentalRequest> findByTenantId(Long tenantId);

    List<RentalRequest> findByPropertyOwnerId(Long ownerId);

    List<RentalRequest> findByStatus(RequestStatus status);

    boolean existsByPropertyIdAndStatus(Long propertyId, RequestStatus status);
}