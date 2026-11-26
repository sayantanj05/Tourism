package com.tourism.controller;

import com.tourism.dto.request.DestinationCreateRequest;
import com.tourism.dto.request.DestinationSearchRequest;
import com.tourism.dto.request.DestinationUpdateRequest;
import com.tourism.dto.response.DestinationListResponse;
import com.tourism.dto.response.DestinationResponse;
import com.tourism.service.DestinationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/destinations")
public class DestinationController {
    private final DestinationService destinationService;

    public DestinationController(DestinationService destinationService) {
        this.destinationService = destinationService;
    }

    @PostMapping
    public ResponseEntity<DestinationResponse> create(@Valid @RequestBody DestinationCreateRequest request) {
        DestinationResponse response = destinationService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DestinationResponse> getById(@PathVariable UUID id) {
        DestinationResponse response = destinationService.getById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<DestinationListResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) java.math.BigDecimal minPrice,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDirection) {
        DestinationSearchRequest request = new DestinationSearchRequest();
        request.setKeyword(keyword);
        request.setCity(city);
        request.setCountry(country);
        request.setAvailable(available);
        request.setMinPrice(minPrice);
        request.setMaxPrice(maxPrice);
        request.setPage(page);
        request.setSize(size);
        request.setSortBy(sortBy);
        request.setSortDirection(sortDirection);
        DestinationListResponse response = destinationService.search(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DestinationResponse> update(@PathVariable UUID id, @Valid @RequestBody DestinationUpdateRequest request) {
        DestinationResponse response = destinationService.update(id, request);
        return ResponseEntity.ok(response);
    }
}
