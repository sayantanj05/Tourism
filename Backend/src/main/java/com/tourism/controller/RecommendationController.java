package com.tourism.controller;

import com.tourism.dto.response.RecommendationListResponse;
import com.tourism.recommendation.service.RecommendationEngineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recommendations")
public class RecommendationController {
    private final RecommendationEngineService recommendationEngineService;

    public RecommendationController(RecommendationEngineService recommendationEngineService) {
        this.recommendationEngineService = recommendationEngineService;
    }

    @GetMapping
    public ResponseEntity<RecommendationListResponse> recommend(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        RecommendationListResponse response = recommendationEngineService.recommend(userId, latitude, longitude, radiusKm, available, page, size);
        return ResponseEntity.ok(response);
    }
}
