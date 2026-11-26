package com.tourism.recommendation.service;

import com.tourism.dto.response.RecommendationItemDto;
import com.tourism.dto.response.RecommendationListResponse;
import com.tourism.entity.Destination;
import com.tourism.recommendation.scoring.BaselineRecommendationScorer;
import com.tourism.repository.DestinationRepository;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RecommendationEngineService {
    private final DestinationRepository destinationRepository;
    private final BaselineRecommendationScorer scorer;
    private static final double MAX_RADIUS_KM = 500.0;

    public RecommendationEngineService(DestinationRepository destinationRepository, BaselineRecommendationScorer scorer) {
        this.destinationRepository = destinationRepository;
        this.scorer = scorer;
    }

    @Transactional(readOnly = true)
    public RecommendationListResponse recommend(String userId, Double latitude, Double longitude,
                                               Double radiusKm, Boolean available,
                                               Integer page, Integer size) {
        validate(latitude, longitude, radiusKm, page, size);
        int p = page == null ? 0 : page;
        int s = size == null ? 20 : size;
        if (s > 100) s = 100;
        List<String> preferredCategories = Collections.emptyList();
        List<Destination> candidates = new ArrayList<>();
        if (latitude != null && longitude != null && radiusKm != null) {
            double radiusMeters = radiusKm * 1000.0;
            Page<Object[]> nearby = destinationRepository.findNearby(latitude, longitude, radiusMeters, available, Pageable.unpaged());
            Set<UUID> seen = new HashSet<>();
            for (Object[] row : nearby.getContent()) {
                UUID id = (UUID) row[0];
                if (seen.add(id)) {
                    destinationRepository.findById(id).ifPresent(candidates::add);
                }
            }
        } else {
            if (available != null && available) {
                candidates.addAll(destinationRepository.findAll().stream().filter(d -> Boolean.TRUE.equals(d.getIsAvailable())).collect(Collectors.toList()));
            } else {
                candidates.addAll(destinationRepository.findAll());
            }
        }
        List<BaselineRecommendationScorer.ScoredDestination> scored = candidates.stream()
                .map(d -> {
                    Double dist = null;
                    if (latitude != null && longitude != null && d.getGeoLocation() != null) {
                        Point pnt = d.getGeoLocation();
                        double dx = pnt.getX() - longitude;
                        double dy = pnt.getY() - latitude;
                        dist = Math.sqrt(dx * dx + dy * dy) * 111.0;
                    }
                    return scorer.score(d, dist, preferredCategories, Collections.emptySet());
                })
                .sorted((a, b) -> {
                    int cmp = Double.compare(b.getScore(), a.getScore());
                    if (cmp != 0) return cmp;
                    int nameCmp = a.getDestination().getName().compareToIgnoreCase(b.getDestination().getName());
                    if (nameCmp != 0) return nameCmp;
                    return a.getDestination().getId().compareTo(b.getDestination().getId());
                })
                .collect(Collectors.toList());
        int startIdx = p * s;
        int end = Math.min(startIdx + s, scored.size());
        List<RecommendationItemDto> items = new ArrayList<>();
        for (int i = startIdx; i < end; i++) {
            items.add(mapToDto(scored.get(i)));
        }
        Page<RecommendationItemDto> pageResult = new PageImpl<>(items, PageRequest.of(p, s), scored.size());
        return new RecommendationListResponse(items, pageResult.getNumber(), pageResult.getSize(), pageResult.getTotalElements(), pageResult.getTotalPages());
    }

    public List<Destination> getRankedCandidates(String userId, Double latitude, Double longitude,
                                                Double radiusKm, Boolean available) {
        validate(latitude, longitude, radiusKm, 0, 20);
        List<Destination> candidates = new ArrayList<>();
        if (latitude != null && longitude != null && radiusKm != null) {
            double radiusMeters = radiusKm * 1000.0;
            Page<Object[]> nearby = destinationRepository.findNearby(latitude, longitude, radiusMeters, available, Pageable.unpaged());
            Set<UUID> seen = new HashSet<>();
            for (Object[] row : nearby.getContent()) {
                UUID id = (UUID) row[0];
                if (seen.add(id)) {
                    destinationRepository.findById(id).ifPresent(candidates::add);
                }
            }
        } else {
            if (available != null && available) {
                candidates.addAll(destinationRepository.findAll().stream().filter(d -> Boolean.TRUE.equals(d.getIsAvailable())).collect(Collectors.toList()));
            } else {
                candidates.addAll(destinationRepository.findAll());
            }
        }
        List<BaselineRecommendationScorer.ScoredDestination> scored = candidates.stream()
                .map(d -> {
                    Double dist = null;
                    if (latitude != null && longitude != null && d.getGeoLocation() != null) {
                        Point pnt = d.getGeoLocation();
                        double dx = pnt.getX() - longitude;
                        double dy = pnt.getY() - latitude;
                        dist = Math.sqrt(dx * dx + dy * dy) * 111.0;
                    }
                    return scorer.score(d, dist, Collections.emptyList(), Collections.emptySet());
                })
                .sorted((a, b) -> {
                    int cmp = Double.compare(b.getScore(), a.getScore());
                    if (cmp != 0) return cmp;
                    int nameCmp = a.getDestination().getName().compareToIgnoreCase(b.getDestination().getName());
                    if (nameCmp != 0) return nameCmp;
                    return a.getDestination().getId().compareTo(b.getDestination().getId());
                })
                .collect(Collectors.toList());
        return scored.stream().map(BaselineRecommendationScorer.ScoredDestination::getDestination).collect(Collectors.toList());
    }
    public List<BaselineRecommendationScorer.ScoredDestination> getRankedScoredCandidates(String userId, Double latitude, Double longitude,
                                                Double radiusKm, Boolean available) {
        validate(latitude, longitude, radiusKm, 0, 20);
        List<Destination> candidates = new ArrayList<>();
        if (latitude != null && longitude != null && radiusKm != null) {
            double radiusMeters = radiusKm * 1000.0;
            Page<Object[]> nearby = destinationRepository.findNearby(latitude, longitude, radiusMeters, available, Pageable.unpaged());
            Set<UUID> seen = new HashSet<>();
            for (Object[] row : nearby.getContent()) {
                UUID id = (UUID) row[0];
                if (seen.add(id)) {
                    destinationRepository.findById(id).ifPresent(candidates::add);
                }
            }
        } else {
            if (available != null && available) {
                candidates.addAll(destinationRepository.findAll().stream().filter(d -> Boolean.TRUE.equals(d.getIsAvailable())).collect(Collectors.toList()));
            } else {
                candidates.addAll(destinationRepository.findAll());
            }
        }
        return candidates.stream()
                .map(d -> {
                    Double dist = null;
                    if (latitude != null && longitude != null && d.getGeoLocation() != null) {
                        Point pnt = d.getGeoLocation();
                        double dx = pnt.getX() - longitude;
                        double dy = pnt.getY() - latitude;
                        dist = Math.sqrt(dx * dx + dy * dy) * 111.0;
                    }
                    return scorer.score(d, dist, Collections.emptyList(), Collections.emptySet());
                })
                .sorted((a, b) -> {
                    int cmp = Double.compare(b.getScore(), a.getScore());
                    if (cmp != 0) return cmp;
                    int nameCmp = a.getDestination().getName().compareToIgnoreCase(b.getDestination().getName());
                    if (nameCmp != 0) return nameCmp;
                    return a.getDestination().getId().compareTo(b.getDestination().getId());
                })
                .collect(Collectors.toList());
    }
    private void validate(Double latitude, Double longitude, Double radiusKm, Integer page, Integer size) {
        if ((latitude == null && longitude != null) || (latitude != null && longitude == null)) {
            throw new IllegalArgumentException("latitude and longitude must be provided together");
        }
        if (latitude != null && (latitude < -90 || latitude > 90)) {
            throw new IllegalArgumentException("latitude must be between -90 and 90");
        }
        if (longitude != null && (longitude < -180 || longitude > 180)) {
            throw new IllegalArgumentException("longitude must be between -180 and 180");
        }
        if (radiusKm != null) {
            if (radiusKm <= 0) throw new IllegalArgumentException("radiusKm must be greater than 0");
            if (radiusKm > MAX_RADIUS_KM) throw new IllegalArgumentException("radiusKm exceeds maximum allowed of " + MAX_RADIUS_KM);
        }
        if (page != null && page < 0) throw new IllegalArgumentException("page must be >= 0");
        if (size != null && (size < 1 || size > 100)) throw new IllegalArgumentException("size must be between 1 and 100");
    }

    private RecommendationItemDto mapToDto(BaselineRecommendationScorer.ScoredDestination scored) {
        Destination d = scored.getDestination();
        RecommendationItemDto dto = new RecommendationItemDto();
        dto.setDestinationId(d.getId());
        dto.setName(d.getName());
        dto.setDescription(d.getDescription());
        dto.setCity(d.getCity());
        dto.setCountry(d.getCountry());
        dto.setRating(d.getRating());
        dto.setIsAvailable(d.getIsAvailable());
        dto.setBasePricePerNight(d.getBasePricePerNight());
        dto.setDistanceKm(scored.getDistanceKm());
        dto.setScore(scored.getScore());
        dto.setExplanation(scored.getExplanation());
        if (d.getGeoLocation() != null) {
            Point pnt = d.getGeoLocation();
            dto.setLongitude(pnt.getX());
            dto.setLatitude(pnt.getY());
        }
        return dto;
    }
}
