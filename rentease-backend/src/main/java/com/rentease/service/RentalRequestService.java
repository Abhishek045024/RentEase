
package com.rentease.service;

import com.rentease.dto.RentalRequestRequest;
import com.rentease.dto.RentalRequestResponse;
import com.rentease.entity.Property;
import com.rentease.entity.RentalRequest;
import com.rentease.entity.RequestStatus;
import com.rentease.entity.Role;
import com.rentease.entity.User;
import com.rentease.repository.PropertyRepository;
import com.rentease.repository.RentalRequestRepository;
import com.rentease.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RentalRequestService {

    private final RentalRequestRepository rentalRequestRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    public RentalRequestService(
            RentalRequestRepository rentalRequestRepository,
            PropertyRepository propertyRepository,
            UserRepository userRepository) {

        this.rentalRequestRepository = rentalRequestRepository;
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
    }

    // Tenant submits rental request
    @Transactional
    public RentalRequestResponse createRequest(
            RentalRequestRequest request) {

        User tenant = userRepository.findById(request.getTenantId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Tenant not found"));

        if (tenant.getRole() != Role.TENANT) {
            throw new IllegalArgumentException(
                    "Only tenants can submit rental requests");
        }

        Property property = propertyRepository.findById(
                        request.getPropertyId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Property not found"));

        if (!Boolean.TRUE.equals(property.getAvailability())) {
            throw new IllegalArgumentException(
                    "Property is not available");
        }

        if (property.getOwner().getId().equals(tenant.getId())) {
            throw new IllegalArgumentException(
                    "Owner cannot request their own property");
        }

        if (rentalRequestRepository.existsByPropertyIdAndStatus(
                property.getId(), RequestStatus.APPROVED)) {

            throw new IllegalArgumentException(
                    "Property already has an approved rental request");
        }

        RentalRequest rentalRequest = new RentalRequest();

        rentalRequest.setTenant(tenant);
        rentalRequest.setProperty(property);
        rentalRequest.setRequestDate(LocalDateTime.now());
        rentalRequest.setStatus(RequestStatus.PENDING);

        RentalRequest savedRequest =
                rentalRequestRepository.save(rentalRequest);

        return convertToResponse(savedRequest);
    }

    // Tenant views their requests
    @Transactional(readOnly = true)
    public List<RentalRequestResponse> getTenantRequests(Long tenantId) {

        return rentalRequestRepository.findByTenantId(tenantId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Owner views requests for their properties
    @Transactional(readOnly = true)
    public List<RentalRequestResponse> getOwnerRequests(Long ownerId) {

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Owner not found"));

        if (owner.getRole() != Role.OWNER) {
            throw new IllegalArgumentException(
                    "User is not an owner");
        }

        return rentalRequestRepository.findByPropertyOwnerId(ownerId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Owner approves rental request
    @Transactional
    public RentalRequestResponse approveRequest(
            Long requestId, Long ownerId) {

        RentalRequest rentalRequest = getRequest(requestId);

        validateOwner(rentalRequest, ownerId);
        validatePendingRequest(rentalRequest);

        Property property = rentalRequest.getProperty();

        if (!Boolean.TRUE.equals(property.getAvailability())) {
            throw new IllegalArgumentException(
                    "Property is not available");
        }

        rentalRequest.setStatus(RequestStatus.APPROVED);
        property.setAvailability(false);

        propertyRepository.save(property);

        RentalRequest updatedRequest =
                rentalRequestRepository.save(rentalRequest);

        return convertToResponse(updatedRequest);
    }

    // Owner rejects rental request
    @Transactional
    public RentalRequestResponse rejectRequest(
            Long requestId, Long ownerId) {

        RentalRequest rentalRequest = getRequest(requestId);

        validateOwner(rentalRequest, ownerId);
        validatePendingRequest(rentalRequest);

        rentalRequest.setStatus(RequestStatus.REJECTED);

        RentalRequest updatedRequest =
                rentalRequestRepository.save(rentalRequest);

        return convertToResponse(updatedRequest);
    }

    // Tenant cancels pending request
    @Transactional
    public RentalRequestResponse cancelRequest(
            Long requestId, Long tenantId) {

        RentalRequest rentalRequest = getRequest(requestId);

        if (!rentalRequest.getTenant().getId().equals(tenantId)) {
            throw new IllegalArgumentException(
                    "You cannot cancel another tenant's request");
        }

        validatePendingRequest(rentalRequest);

        rentalRequest.setStatus(RequestStatus.CANCELLED);

        RentalRequest updatedRequest =
                rentalRequestRepository.save(rentalRequest);

        return convertToResponse(updatedRequest);
    }

    // Find rental request
    private RentalRequest getRequest(Long requestId) {

        return rentalRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Rental request not found"));
    }

    // Validate owner
    private void validateOwner(
            RentalRequest rentalRequest, Long ownerId) {

        if (!rentalRequest.getProperty().getOwner()
                .getId().equals(ownerId)) {

            throw new IllegalArgumentException(
                    "You cannot manage another owner's request");
        }
    }

    // Validate request status
    private void validatePendingRequest(
            RentalRequest rentalRequest) {

        if (rentalRequest.getStatus() != RequestStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending requests can be processed");
        }
    }

    // Entity to DTO conversion
    private RentalRequestResponse convertToResponse(
            RentalRequest rentalRequest) {

        RentalRequestResponse response =
                new RentalRequestResponse();

        response.setId(rentalRequest.getId());
        response.setRequestDate(rentalRequest.getRequestDate());
        response.setStatus(rentalRequest.getStatus().name());

        response.setTenantId(
                rentalRequest.getTenant().getId());

        response.setTenantName(
                rentalRequest.getTenant().getName());

        response.setPropertyId(
                rentalRequest.getProperty().getId());

        response.setPropertyTitle(
                rentalRequest.getProperty().getTitle());

        return response;
    }
}
