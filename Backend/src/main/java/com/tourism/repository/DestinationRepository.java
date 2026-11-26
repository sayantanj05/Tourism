package com.tourism.repository;

import com.tourism.entity.Destination;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, UUID>, JpaSpecificationExecutor<Destination> {
    Optional<Destination> findByMongoId(String mongoId);
    boolean existsByMongoId(String mongoId);

    @Query(value = "SELECT d.*, ST_Distance(d.geo_location::geography, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography) / 1000.0 as distance_km " +
            "FROM public.destinations d " +
            "WHERE d.geo_location IS NOT NULL " +
            "AND ST_DWithin(d.geo_location::geography, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography, :radiusMeters) " +
            "AND (:available IS NULL OR d.is_available = :available) " +
            "ORDER BY distance_km ASC",
            countQuery = "SELECT COUNT(*) " +
                    "FROM public.destinations d " +
                    "WHERE d.geo_location IS NOT NULL " +
                    "AND ST_DWithin(d.geo_location::geography, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography, :radiusMeters) " +
                    "AND (:available IS NULL OR d.is_available = :available)",
            nativeQuery = true)
    Page<Object[]> findNearby(@Param("latitude") double latitude,
                             @Param("longitude") double longitude,
                             @Param("radiusMeters") double radiusMeters,
                             @Param("available") Boolean available,
                             Pageable pageable);
}


