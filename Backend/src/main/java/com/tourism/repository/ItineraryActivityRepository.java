package com.tourism.repository;

import com.tourism.entity.ItineraryActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ItineraryActivityRepository extends JpaRepository<ItineraryActivity, UUID> {
    List<ItineraryActivity> findByDayIdOrderBySequenceOrderAsc(UUID dayId);
}
