package com.tourism.controller;

import com.tourism.dto.response.DestinationNearbyListResponse;
import com.tourism.service.DestinationNearbyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/destinations")
public class DestinationNearbyController {
    private final DestinationNearbyService destinationNearbyService;

    public DestinationNearbyController(DestinationNearbyService destinationNearbyService) {
        this.destinationNearbyService = destinationNearbyService;
    }

    @GetMapping("/nearby")
    public ResponseEntity<DestinationNearbyListResponse> nearby(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam double radiusKm,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        DestinationNearbyListResponse response = destinationNearbyService.findNearby(latitude, longitude, radiusKm, available, page, size);
        return ResponseEntity.ok(response);
    }
}
