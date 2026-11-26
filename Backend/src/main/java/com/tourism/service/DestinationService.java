package com.tourism.service;

import com.tourism.dto.request.DestinationCreateRequest;
import com.tourism.dto.request.DestinationSearchRequest;
import com.tourism.dto.request.DestinationUpdateRequest;
import com.tourism.dto.response.DestinationListResponse;
import com.tourism.dto.response.DestinationResponse;
import com.tourism.entity.Destination;
import com.tourism.exception.ResourceNotFoundException;
import com.tourism.repository.DestinationRepository;
import jakarta.persistence.criteria.Predicate;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class DestinationService {
    private final DestinationRepository destinationRepository;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("name", "city", "country", "basePricePerNight", "rating", "createdAt");

    public DestinationService(DestinationRepository destinationRepository) {
        this.destinationRepository = destinationRepository;
    }

    @Transactional
    public DestinationResponse create(DestinationCreateRequest request) {
        if (destinationRepository.existsByMongoId(request.getMongoId())) {
            throw new org.springframework.dao.DataIntegrityViolationException("Destination with mongoId already exists");
        }
        Destination destination = new Destination();
        destination.setId(UUID.randomUUID());
        destination.setMongoId(request.getMongoId());
        destination.setName(request.getName());
        destination.setBasePricePerNight(request.getBasePricePerNight());
        if (request.getIsAvailable() == null) {
            destination.setIsAvailable(Boolean.TRUE);
        } else {
            destination.setIsAvailable(request.getIsAvailable());
        }
        destination.setRating(request.getRating());
        destination.setCity(request.getCity());
        destination.setCountry(request.getCountry());
        destination.setDescription(request.getDescription());
        destination.setCreatedAt(OffsetDateTime.now());
        Destination saved = destinationRepository.save(destination);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public DestinationResponse getById(UUID id) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found"));
        return mapToResponse(destination);
    }

    @Transactional(readOnly = true)
    public DestinationListResponse search(DestinationSearchRequest request) {
        int page = request.getPage() == null ? 0 : request.getPage();
        int size = request.getSize() == null ? 20 : request.getSize();
        if (size > 100) {
            size = 100;
        }
        String sortBy = request.getSortBy() == null ? "name" : request.getSortBy();
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            sortBy = "name";
        }
        String sortDirection = request.getSortDirection() == null ? "asc" : request.getSortDirection().toLowerCase();
        Sort sort = "desc".equals(sortDirection) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<Destination> spec = buildSpecification(request);
        Page<Destination> result = destinationRepository.findAll(spec, pageable);
        List<DestinationResponse> items = result.getContent().stream().map(this::mapToResponse).toList();
        return new DestinationListResponse(items, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public DestinationResponse update(UUID id, DestinationUpdateRequest request) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found"));
        if (request.getMongoId() != null && !request.getMongoId().equals(destination.getMongoId())) {
            if (destinationRepository.existsByMongoId(request.getMongoId())) {
                throw new org.springframework.dao.DataIntegrityViolationException("Destination with mongoId already exists");
            }
            destination.setMongoId(request.getMongoId());
        }
        if (request.getName() != null) {
            destination.setName(request.getName());
        }
        if (request.getBasePricePerNight() != null) {
            destination.setBasePricePerNight(request.getBasePricePerNight());
        }
        if (request.getIsAvailable() != null) {
            destination.setIsAvailable(request.getIsAvailable());
        }
        if (request.getRating() != null) {
            destination.setRating(request.getRating());
        }
        if (request.getCity() != null) {
            destination.setCity(request.getCity());
        }
        if (request.getCountry() != null) {
            destination.setCountry(request.getCountry());
        }
        if (request.getDescription() != null) {
            destination.setDescription(request.getDescription());
        }
        Destination saved = destinationRepository.save(destination);
        return mapToResponse(saved);
    }

    private Specification<Destination> buildSpecification(DestinationSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
                String likePattern = "%" + request.getKeyword().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), likePattern),
                        cb.like(cb.lower(root.get("description")), likePattern)
                ));
            }
            if (request.getCity() != null && !request.getCity().isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("city")), request.getCity().toLowerCase()));
            }
            if (request.getCountry() != null && !request.getCountry().isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("country")), request.getCountry().toLowerCase()));
            }
            if (request.getAvailable() != null) {
                predicates.add(cb.equal(root.get("isAvailable"), request.getAvailable()));
            }
            if (request.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("basePricePerNight"), request.getMinPrice()));
            }
            if (request.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("basePricePerNight"), request.getMaxPrice()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private DestinationResponse mapToResponse(Destination destination) {
        DestinationResponse response = new DestinationResponse();
        response.setId(destination.getId());
        response.setMongoId(destination.getMongoId());
        response.setName(destination.getName());
        response.setDescription(destination.getDescription());
        response.setCity(destination.getCity());
        response.setCountry(destination.getCountry());
        response.setBasePricePerNight(destination.getBasePricePerNight());
        response.setIsAvailable(destination.getIsAvailable());
        response.setRating(destination.getRating());
        response.setCreatedAt(destination.getCreatedAt());
        if (destination.getGeoLocation() != null) {
            Point point = destination.getGeoLocation();
            response.setLongitude(point.getX());
            response.setLatitude(point.getY());
        }
        return response;
    }
}
