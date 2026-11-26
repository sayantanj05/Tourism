package com.tourism.recommendation.service;

import com.tourism.dto.response.RecommendationListResponse;
import com.tourism.recommendation.scoring.BaselineRecommendationScorer;
import com.tourism.repository.DestinationCategoryRepository;
import com.tourism.repository.DestinationRepository;
import com.tourism.repository.UserPreferenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationEngineServiceTest {
    @Mock
    private DestinationRepository destinationRepository;
    @Mock
    private UserPreferenceRepository userPreferenceRepository;
    @Mock
    private DestinationCategoryRepository destinationCategoryRepository;
    @Mock
    private BaselineRecommendationScorer scorer;

    @InjectMocks
    private RecommendationEngineService service;

    @Test
    void emptyCandidates() {
        when(destinationRepository.findAll()).thenReturn(Collections.emptyList());
        RecommendationListResponse res = service.recommend(null, null, null, null, null, null, null);
        assertNotNull(res);
        assertEquals(0, res.getTotalElements());
    }

    @Test
    void unknownUserNoPreferences() {
        when(destinationRepository.findAll()).thenReturn(Collections.emptyList());
        RecommendationListResponse res = service.recommend("unknown", null, null, null, null, null, null);
        assertNotNull(res);
    }
}

