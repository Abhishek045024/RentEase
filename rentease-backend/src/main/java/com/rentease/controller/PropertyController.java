
package com.rentease.controller;

import com.rentease.dto.PropertyRequest;
import com.rentease.dto.PropertyResponse;
import com.rentease.service.PropertyService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    // Add Property
    @PostMapping
    public ResponseEntity<PropertyResponse> addProperty(
            @RequestBody PropertyRequest request) {

        PropertyResponse response =
                propertyService.addProperty(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get All Available Properties
    @GetMapping
    public ResponseEntity<List<PropertyResponse>> getAllProperties() {

        return ResponseEntity.ok(
                propertyService.getAllAvailableProperties()
        );
    }

    // Get Property By ID
    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponse> getPropertyById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                propertyService.getPropertyById(id)
        );
    }

    // Get Properties By Owner
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<PropertyResponse>> getPropertiesByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                propertyService.getPropertiesByOwner(ownerId)
        );
    }

    // Update Property
    @PutMapping("/{id}")
    public ResponseEntity<PropertyResponse> updateProperty(
            @PathVariable Long id,
            @RequestBody PropertyRequest request) {

        return ResponseEntity.ok(
                propertyService.updateProperty(id, request)
        );
    }

    // Delete Property
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProperty(
            @PathVariable Long id,
            @RequestParam Long ownerId) {

        propertyService.deleteProperty(id, ownerId);

        return ResponseEntity.noContent().build();
    }

    // Search By Location
    @GetMapping("/search/location")
    public ResponseEntity<List<PropertyResponse>> searchByLocation(
            @RequestParam String location) {

        return ResponseEntity.ok(
                propertyService.searchByLocation(location)
        );
    }

    // Search By Property Type
    @GetMapping("/search/type")
    public ResponseEntity<List<PropertyResponse>> searchByPropertyType(
            @RequestParam String propertyType) {

        return ResponseEntity.ok(
                propertyService.searchByPropertyType(propertyType)
        );
    }
}
