package com.tourism.controller;

import com.tourism.dto.request.ItineraryCreateRequest;
import com.tourism.dto.request.ItineraryPlanRequest;
import com.tourism.dto.response.ItineraryPlanResponse;
import com.tourism.dto.response.ItineraryResponse;
import com.tourism.itinerary.service.ItineraryPlanningService;
import com.tourism.service.ItineraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/itineraries")
public class ItineraryController {
    private final ItineraryService itineraryService;
    private final ItineraryPlanningService planningService;

    public ItineraryController(ItineraryService itineraryService, ItineraryPlanningService planningService) {
        this.itineraryService = itineraryService;
        this.planningService = planningService;
    }

    @PostMapping
    public ResponseEntity<ItineraryResponse> create(@Valid @RequestBody ItineraryCreateRequest request) {
        ItineraryResponse response = itineraryService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItineraryResponse> get(@PathVariable UUID id) {
        ItineraryResponse response = itineraryService.getItinerary(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ItineraryResponse>> getByUser(@RequestParam(required = false) String userId) {
        if (userId == null || userId.isBlank()) {
            return ResponseEntity.ok(List.of());
        }
        List<ItineraryResponse> responses = itineraryService.getByUser(userId);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/plan")
    public ResponseEntity<ItineraryPlanResponse> plan(@Valid @RequestBody ItineraryPlanRequest request) {
        ItineraryPlanResponse response = planningService.plan(request.getLatitude(), request.getLongitude(), request.getRadiusKm(), request.getMaxDestinations());
        return ResponseEntity.ok(response);
    }
}
