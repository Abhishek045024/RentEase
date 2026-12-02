
package com.rentease.service;

import com.rentease.dto.PropertyRequest;
import com.rentease.dto.PropertyResponse;
import com.rentease.entity.Property;
import com.rentease.entity.Role;
import com.rentease.entity.User;
import com.rentease.repository.PropertyRepository;
import com.rentease.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    public PropertyService(
            PropertyRepository propertyRepository,
            UserRepository userRepository) {

        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
    }

    // Add Property
    @Transactional
    public PropertyResponse addProperty(PropertyRequest request) {

        validateProperty(request);

        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Owner not found"));

        if (owner.getRole() != Role.OWNER) {
            throw new IllegalArgumentException(
                    "Only owners can add properties");
        }

        Property property = new Property();

        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setLocation(request.getLocation());
        property.setRent(request.getRent());
        property.setBedrooms(request.getBedrooms());
        property.setBathrooms(request.getBathrooms());
        property.setPropertyType(request.getPropertyType());
        property.setAvailability(true);
        property.setOwner(owner);

        Property savedProperty = propertyRepository.save(property);

        return convertToResponse(savedProperty);
    }

    // Get All Available Properties
    @Transactional(readOnly = true)
    public List<PropertyResponse> getAllAvailableProperties() {

        return propertyRepository.findByAvailabilityTrue()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get Property By ID
    @Transactional(readOnly = true)
    public PropertyResponse getPropertyById(Long propertyId) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Property not found"));

        return convertToResponse(property);
    }

    // Get Properties By Owner
    @Transactional(readOnly = true)
    public List<PropertyResponse> getPropertiesByOwner(Long ownerId) {

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Owner not found"));

        if (owner.getRole() != Role.OWNER) {
            throw new IllegalArgumentException(
                    "User is not an owner");
        }

        return propertyRepository.findByOwnerId(ownerId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Update Property
    @Transactional
    public PropertyResponse updateProperty(
            Long propertyId,
            PropertyRequest request) {

        validateProperty(request);

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Property not found"));

        if (!property.getOwner().getId().equals(request.getOwnerId())) {
            throw new IllegalArgumentException(
                    "You cannot update another owner's property");
        }

        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setLocation(request.getLocation());
        property.setRent(request.getRent());
        property.setBedrooms(request.getBedrooms());
        property.setBathrooms(request.getBathrooms());
        property.setPropertyType(request.getPropertyType());

        Property updatedProperty = propertyRepository.save(property);

        return convertToResponse(updatedProperty);
    }

    // Delete Property
    @Transactional
    public void deleteProperty(Long propertyId, Long ownerId) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Property not found"));

        if (!property.getOwner().getId().equals(ownerId)) {
            throw new IllegalArgumentException(
                    "You cannot delete another owner's property");
        }

        if (!property.getRentalRequests().isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot delete property with rental requests");
        }

        propertyRepository.delete(property);
    }

    // Search Properties By Location
    @Transactional(readOnly = true)
    public List<PropertyResponse> searchByLocation(String location) {

        return propertyRepository
                .findByLocationContainingIgnoreCase(location)
                .stream()
                .filter(property -> Boolean.TRUE.equals(
                        property.getAvailability()))
                .map(this::convertToResponse)
                .toList();
    }

    // Search Properties By Type
    @Transactional(readOnly = true)
    public List<PropertyResponse> searchByPropertyType(
            String propertyType) {

        return propertyRepository
                .findByPropertyTypeIgnoreCase(propertyType)
                .stream()
                .filter(property -> Boolean.TRUE.equals(
                        property.getAvailability()))
                .map(this::convertToResponse)
                .toList();
    }

    // Validate Property Details
    private void validateProperty(PropertyRequest request) {

        if (request.getTitle() == null ||
                request.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "Property title is required");
        }

        if (request.getLocation() == null ||
                request.getLocation().isBlank()) {
            throw new IllegalArgumentException(
                    "Property location is required");
        }

        if (request.getRent() == null || request.getRent() <= 0) {
            throw new IllegalArgumentException(
                    "Rent must be greater than zero");
        }

        if (request.getOwnerId() == null) {
            throw new IllegalArgumentException(
                    "Owner ID is required");
        }

        if (request.getBedrooms() == null ||
                request.getBedrooms() < 0) {
            throw new IllegalArgumentException(
                    "Bedrooms cannot be negative");
        }

        if (request.getBathrooms() == null ||
                request.getBathrooms() < 0) {
            throw new IllegalArgumentException(
                    "Bathrooms cannot be negative");
        }

        if (request.getPropertyType() == null ||
                request.getPropertyType().isBlank()) {
            throw new IllegalArgumentException(
                    "Property type is required");
        }
    }

    // Entity to DTO Conversion
    private PropertyResponse convertToResponse(Property property) {

        PropertyResponse response = new PropertyResponse();

        response.setId(property.getId());
        response.setTitle(property.getTitle());
        response.setDescription(property.getDescription());
        response.setLocation(property.getLocation());
        response.setRent(property.getRent());
        response.setBedrooms(property.getBedrooms());
        response.setBathrooms(property.getBathrooms());
        response.setPropertyType(property.getPropertyType());
        response.setAvailability(property.getAvailability());
        response.setOwnerId(property.getOwner().getId());
        response.setOwnerName(property.getOwner().getName());

        return response;
    }
}
