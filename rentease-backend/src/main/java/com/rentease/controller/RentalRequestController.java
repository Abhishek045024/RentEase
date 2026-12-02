
package com.rentease.controller;

import com.rentease.dto.RentalRequestRequest;
import com.rentease.dto.RentalRequestResponse;
import com.rentease.service.RentalRequestService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RentalRequestController {

    private final RentalRequestService rentalRequestService;

    public RentalRequestController(
            RentalRequestService rentalRequestService) {
        this.rentalRequestService = rentalRequestService;
    }

    // Tenant creates rental request
    @PostMapping
    public ResponseEntity<RentalRequestResponse> createRequest(
            @RequestBody RentalRequestRequest request) {

        RentalRequestResponse response =
                rentalRequestService.createRequest(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get tenant requests
    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<RentalRequestResponse>> getTenantRequests(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                rentalRequestService.getTenantRequests(tenantId)
        );
    }

    // Get owner requests
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<RentalRequestResponse>> getOwnerRequests(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                rentalRequestService.getOwnerRequests(ownerId)
        );
    }

    // Owner approves request
    @PatchMapping("/{requestId}/approve")
    public ResponseEntity<RentalRequestResponse> approveRequest(
            @PathVariable Long requestId,
            @RequestParam Long ownerId) {

        return ResponseEntity.ok(
                rentalRequestService.approveRequest(
                        requestId, ownerId)
        );
    }

    // Owner rejects request
    @PatchMapping("/{requestId}/reject")
    public ResponseEntity<RentalRequestResponse> rejectRequest(
            @PathVariable Long requestId,
            @RequestParam Long ownerId) {

        return ResponseEntity.ok(
                rentalRequestService.rejectRequest(
                        requestId, ownerId)
        );
    }

    // Tenant cancels request
    @PatchMapping("/{requestId}/cancel")
    public ResponseEntity<RentalRequestResponse> cancelRequest(
            @PathVariable Long requestId,
            @RequestParam Long tenantId) {

        return ResponseEntity.ok(
                rentalRequestService.cancelRequest(
                        requestId, tenantId)
        );
    }
}
