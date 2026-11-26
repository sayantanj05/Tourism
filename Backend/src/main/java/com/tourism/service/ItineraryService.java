package com.tourism.service;

import com.tourism.dto.request.ItineraryCreateRequest;
import com.tourism.dto.response.ItineraryActivityDto;
import com.tourism.dto.response.ItineraryDayDto;
import com.tourism.dto.response.ItineraryResponse;
import com.tourism.entity.Destination;
import com.tourism.entity.Itinerary;
import com.tourism.entity.ItineraryActivity;
import com.tourism.entity.ItineraryDay;
import com.tourism.repository.DestinationRepository;
import com.tourism.repository.ItineraryActivityRepository;
import com.tourism.repository.ItineraryDayRepository;
import com.tourism.repository.ItineraryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ItineraryService {
    private final ItineraryRepository itineraryRepository;
    private final ItineraryDayRepository itineraryDayRepository;
    private final ItineraryActivityRepository itineraryActivityRepository;
    private final DestinationRepository destinationRepository;

    public ItineraryService(ItineraryRepository itineraryRepository,
                            ItineraryDayRepository itineraryDayRepository,
                            ItineraryActivityRepository itineraryActivityRepository,
                            DestinationRepository destinationRepository) {
        this.itineraryRepository = itineraryRepository;
        this.itineraryDayRepository = itineraryDayRepository;
        this.itineraryActivityRepository = itineraryActivityRepository;
        this.destinationRepository = destinationRepository;
    }

    @Transactional
    public ItineraryResponse create(ItineraryCreateRequest request) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (request.getDays() == null || request.getDays() <= 0) {
            throw new IllegalArgumentException("days must be positive");
        }
        if (request.getDestinationIds() == null || request.getDestinationIds().isEmpty()) {
            throw new IllegalArgumentException("destinationIds are required");
        }
        Set<UUID> uniqueIds = new LinkedHashSet<>(request.getDestinationIds());
        List<Destination> destinations = new ArrayList<>();
        for (UUID id : uniqueIds) {
            destinations.add(destinationRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Destination not found: " + id)));
        }
        Itinerary itinerary = new Itinerary();
        itinerary.setId(UUID.randomUUID());
        itinerary.setCreatorId(request.getUserId());
        itinerary.setTitle(request.getTitle());
        itinerary.setIsPublic(Boolean.FALSE);
        itinerary.setCreatedAt(OffsetDateTime.now());
        itinerary.setStatus("draft");
        Itinerary savedItinerary = itineraryRepository.save(itinerary);
        List<ItineraryDay> daysList = new ArrayList<>();
        for (int dayNum = 1; dayNum <= request.getDays(); dayNum++) {
            ItineraryDay day = new ItineraryDay();
            day.setId(UUID.randomUUID());
            day.setItinerary(savedItinerary);
            day.setDayNumber(dayNum);
            daysList.add(itineraryDayRepository.save(day));
        }
        int destIndex = 0;
        for (ItineraryDay day : daysList) {
            int seq = 1;
            // distribute destinations round-robin
            if (!destinations.isEmpty()) {
                // assign up to some destinations per day (simple MVP)
                for (int i = 0; i < Math.min(2, destinations.size()); i++) {
                    if (destIndex >= destinations.size()) break;
                    Destination dest = destinations.get(destIndex++ % destinations.size());
                    ItineraryActivity activity = new ItineraryActivity();
                    activity.setId(UUID.randomUUID());
                    activity.setDay(day);
                    activity.setDestination(dest);
                    activity.setSequenceOrder(seq++);
                    itineraryActivityRepository.save(activity);
                }
            }
        }
        return getItinerary(savedItinerary.getId());
    }

    @Transactional(readOnly = true)
    public ItineraryResponse getItinerary(UUID id) {
        Itinerary itinerary = itineraryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Itinerary not found"));
        List<ItineraryDay> days = itineraryDayRepository.findByItineraryIdOrderByDayNumberAsc(itinerary.getId());
        List<ItineraryDayDto> dayDtos = new ArrayList<>();
        for (ItineraryDay day : days) {
            List<ItineraryActivity> activities = itineraryActivityRepository.findByDayIdOrderBySequenceOrderAsc(day.getId());
            List<ItineraryActivityDto> actDtos = new ArrayList<>();
            for (ItineraryActivity act : activities) {
                ItineraryActivityDto adto = new ItineraryActivityDto();
                adto.setActivityId(act.getId());
                adto.setDestinationId(act.getDestination() != null ? act.getDestination().getId() : null);
                adto.setDestinationName(act.getDestination() != null ? act.getDestination().getName() : null);
                adto.setSequenceOrder(act.getSequenceOrder());
                actDtos.add(adto);
            }
            ItineraryDayDto ddto = new ItineraryDayDto();
            ddto.setDayId(day.getId());
            ddto.setDayNumber(day.getDayNumber());
            ddto.setActivities(actDtos);
            dayDtos.add(ddto);
        }
        ItineraryResponse resp = new ItineraryResponse();
        resp.setId(itinerary.getId());
        resp.setTitle(itinerary.getTitle());
        resp.setCreatorId(itinerary.getCreatorId());
        resp.setStatus(itinerary.getStatus());
        resp.setCreatedAt(itinerary.getCreatedAt());
        resp.setDays(dayDtos);
        return resp;
    }

    @Transactional(readOnly = true)
    public List<ItineraryResponse> getByUser(String userId) {
        List<Itinerary> itineraries = itineraryRepository.findByCreatorId(userId);
        List<ItineraryResponse> result = new ArrayList<>();
        for (Itinerary it : itineraries) {
            result.add(getItinerary(it.getId()));
        }
        return result;
    }
}
