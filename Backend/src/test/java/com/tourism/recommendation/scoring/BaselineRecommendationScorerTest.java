package com.tourism.recommendation.scoring;

import com.tourism.entity.Destination;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class BaselineRecommendationScorerTest {
    private final BaselineRecommendationScorer scorer = new BaselineRecommendationScorer();

    @Test
    void ratingNormalization() {
        Destination d = new Destination();
        d.setName("A");
        d.setRating(new BigDecimal("5.0"));
        BaselineRecommendationScorer.ScoredDestination sd = scorer.score(d, null, Collections.emptyList(), Collections.emptySet());
        assertTrue(sd.getScore() >= 0 && sd.getScore() <= 1);
    }

    @Test
    void missingRatingFallback() {
        Destination d = new Destination();
        d.setName("A");
        d.setRating(null);
        BaselineRecommendationScorer.ScoredDestination sd = scorer.score(d, null, Collections.emptyList(), Collections.emptySet());
        assertNotNull(sd.getScore());
        assertTrue(sd.getScore() >= 0 && sd.getScore() <= 1);
    }

    @Test
    void categoryMatchIncreasesScore() {
        Destination d = new Destination();
        d.setName("Museum");
        d.setRating(new BigDecimal("4.0"));
        BaselineRecommendationScorer.ScoredDestination withCat = scorer.score(d, null, Collections.singletonList("museum"), new HashSet<>(Collections.singletonList("Museum")));
        BaselineRecommendationScorer.ScoredDestination without = scorer.score(d, null, Collections.emptyList(), Collections.emptySet());
        assertTrue(withCat.getScore() >= without.getScore());
    }

    @Test
    void proximityScoring() {
        Destination d = new Destination();
        d.setName("Near");
        d.setRating(new BigDecimal("4.0"));
        BaselineRecommendationScorer.ScoredDestination near = scorer.score(d, 2.0, Collections.emptyList(), Collections.emptySet());
        BaselineRecommendationScorer.ScoredDestination far = scorer.score(d, 100.0, Collections.emptyList(), Collections.emptySet());
        assertTrue(near.getScore() >= far.getScore());
    }

    @Test
    void deterministicTieBreakingNotInScorerButScoresComparable() {
        Destination d1 = new Destination();
        d1.setName("B");
        d1.setRating(new BigDecimal("4.0"));
        Destination d2 = new Destination();
        d2.setName("A");
        d2.setRating(new BigDecimal("4.0"));
        BaselineRecommendationScorer.ScoredDestination s1 = scorer.score(d1, 10.0, Collections.emptyList(), Collections.emptySet());
        BaselineRecommendationScorer.ScoredDestination s2 = scorer.score(d2, 10.0, Collections.emptyList(), Collections.emptySet());
        assertEquals(s1.getScore(), s2.getScore(), 0.0001);
    }

    @Test
    void explanationPresent() {
        Destination d = new Destination();
        d.setName("X");
        d.setRating(new BigDecimal("4.0"));
        BaselineRecommendationScorer.ScoredDestination sd = scorer.score(d, null, Collections.emptyList(), Collections.emptySet());
        assertNotNull(sd.getExplanation());
    }
}
