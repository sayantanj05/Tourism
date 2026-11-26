package com.tourism.repository;

import com.tourism.entity.DestinationCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DestinationCategoryRepository extends JpaRepository<DestinationCategoryEntity, String> {
    @Query(value = "SELECT dc.name FROM public.destination_category_map dcm " +
            "JOIN public.destination_categories dc ON dc.id = dcm.category_id " +
            "WHERE dcm.destination_id = :destinationId", nativeQuery = true)
    List<String> findCategoryNamesByDestinationId(@Param("destinationId") UUID destinationId);
}
