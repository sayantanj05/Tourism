package com.tourism.service;

import com.tourism.dto.response.DestinationNearbyListResponse;
import com.tourism.dto.response.DestinationNearbyResponse;
import com.tourism.exception.ResourceNotFoundException;
import com.tourism.repository.DestinationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DestinationNearbyService {
    private final DestinationRepository destinationRepository;
    private static final double MAX_RADIUS_KM = 500.0;

    public DestinationNearbyService(DestinationRepository destinationRepository) {
        this.destinationRepository = destinationRepository;
    }

    @Transactional(readOnly = true)
    public DestinationNearbyListResponse findNearby(double latitude, double longitude, double radiusKm,
                                                   Boolean available, Integer page, Integer size) {
        validate(latitude, longitude, radiusKm, page, size);
        int p = page == null ? 0 : page;
        int s = size == null ? 20 : size;
        if (s > 100) {
            s = 100;
        }
        double radiusMeters = radiusKm * 1000.0;
        Pageable pageable = PageRequest.of(p, s);
        Page<Object[]> result = destinationRepository.findNearby(latitude, longitude, radiusMeters, available, pageable);
        List<DestinationNearbyResponse> items = new ArrayList<>();
        for (Object[] row : result.getContent()) {
            items.add(mapRow(row));
        }
        return new DestinationNearbyListResponse(items, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    private void validate(double latitude, double longitude, double radiusKm, Integer page, Integer size) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("latitude must be between -90 and 90");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("longitude must be between -180 and 180");
        }
        if (radiusKm <= 0) {
            throw new IllegalArgumentException("radiusKm must be greater than 0");
        }
        if (radiusKm > MAX_RADIUS_KM) {
            throw new IllegalArgumentException("radiusKm exceeds maximum allowed of " + MAX_RADIUS_KM);
        }
        if (page != null && page < 0) {
            throw new IllegalArgumentException("page must be >= 0");
        }
        if (size != null && (size < 1 || size > 100)) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }
    }

    private DestinationNearbyResponse mapRow(Object[] row) {
        DestinationNearbyResponse response = new DestinationNearbyResponse();
        int idx = 0;
        response.setId((UUID) row[idx++]);
        response.setMongoId((String) row[idx++]);
        response.setName((String) row[idx++]);
        Object basePrice = row[idx++];
        if (basePrice != null) {
            response.setBasePricePerNight(new BigDecimal(basePrice.toString()));
        }
        response.setIsAvailable((Boolean) row[idx++]);
        Object rating = row[idx++];
        if (rating != null) {
            response.setRating(new BigDecimal(rating.toString()));
        }
        Object createdAt = row[idx++];
        if (createdAt != null) {
            if (createdAt instanceof Timestamp ts) {
                response.setCreatedAt(ts.toInstant().atOffset(java.time.ZoneOffset.UTC));
            } else if (createdAt instanceof OffsetDateTime odt) {
                response.setCreatedAt(odt);
            }
        }
        Object geo = row[idx++]; // geo_location
        Object city = row[idx++];
        response.setCity((String) city);
        Object country = row[idx++];
        response.setCountry((String) country);
        Object desc = row[idx++];
        response.setDescription((String) desc);
        Object dist = row[idx++];
        if (dist != null) {
            response.setDistanceKm(((Number) dist).doubleValue());
        }
        // Try to extract coordinates if possible
        if (geo != null) {
            try {
                // org.locationtech.jts.geom.Geometry
                org.locationtech.jts.geom.Geometry geom = (org.locationtech.jts.geom.Geometry) geo;
                if (geom.getCentroid() != null) {
                    response.setLongitude(geom.getCentroid().getX());
                    response.setLatitude(geom.getCentroid().getY());
                } else if (geom instanceof org.locationtech.jts.geom.Point p) {
                    response.setLongitude(p.getX());
                    response.setLatitude(p.getY());
                }
            } catch (Exception ignored) {
            }
        }
        return response;
    }
}
