package com.tourism.itinerary;

import com.tourism.dto.request.ItineraryCreateRequest;
import com.tourism.dto.response.ItineraryResponse;
import com.tourism.entity.Destination;
import com.tourism.entity.Itinerary;
import com.tourism.entity.ItineraryActivity;
import com.tourism.entity.ItineraryDay;
import com.tourism.repository.DestinationRepository;
import com.tourism.repository.ItineraryActivityRepository;
import com.tourism.repository.ItineraryDayRepository;
import com.tourism.repository.ItineraryRepository;
import com.tourism.service.ItineraryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItineraryServiceTest {
    @Mock
    private ItineraryRepository itineraryRepository;
    @Mock
    private ItineraryDayRepository itineraryDayRepository;
    @Mock
    private ItineraryActivityRepository itineraryActivityRepository;
    @Mock
    private DestinationRepository destinationRepository;

    @InjectMocks
    private ItineraryService service;

    @Test
    void createValidItinerary() {
        UUID destId = UUID.randomUUID();
        Destination d = new Destination();
        d.setId(destId);
        d.setName("Test Dest");
        when(destinationRepository.findById(destId)).thenReturn(Optional.of(d));
        UUID itId = UUID.randomUUID();
        Itinerary it = new Itinerary();
        it.setId(itId);
        it.setTitle("Trip");
        when(itineraryRepository.save(any(Itinerary.class))).thenReturn(it);
        ItineraryDay day = new ItineraryDay();
        day.setId(UUID.randomUUID());
        day.setDayNumber(1);
        when(itineraryDayRepository.save(any(ItineraryDay.class))).thenReturn(day);
        when(itineraryActivityRepository.save(any(ItineraryActivity.class))).thenReturn(new ItineraryActivity());
        when(itineraryRepository.findById(itId)).thenReturn(Optional.of(it));
        when(itineraryDayRepository.findByItineraryIdOrderByDayNumberAsc(itId)).thenReturn(Collections.singletonList(day));
        when(itineraryActivityRepository.findByDayIdOrderBySequenceOrderAsc(any())).thenReturn(Collections.emptyList());
        ItineraryCreateRequest req = new ItineraryCreateRequest();
        req.setTitle("Trip");
        req.setDays(1);
        req.setDestinationIds(Collections.singletonList(destId));
        ItineraryResponse res = service.create(req);
        assertNotNull(res);
        assertEquals("Trip", res.getTitle());
    }

    @Test
    void invalidDestination() {
        UUID destId = UUID.randomUUID();
        when(destinationRepository.findById(destId)).thenReturn(Optional.empty());
        ItineraryCreateRequest req = new ItineraryCreateRequest();
        req.setTitle("Trip");
        req.setDays(1);
        req.setDestinationIds(Collections.singletonList(destId));
        assertThrows(IllegalArgumentException.class, () -> service.create(req));
    }

    @Test
    void emptyDestinations() {
        ItineraryCreateRequest req = new ItineraryCreateRequest();
        req.setTitle("Trip");
        req.setDays(1);
        req.setDestinationIds(Collections.emptyList());
        assertThrows(IllegalArgumentException.class, () -> service.create(req));
    }
}
