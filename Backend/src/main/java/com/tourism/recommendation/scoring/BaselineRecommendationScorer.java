package com.tourism.recommendation.scoring;

import com.tourism.entity.Destination;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class BaselineRecommendationScorer {
    private static final double WEIGHT_RATING = 0.35;
    private static final double WEIGHT_PROXIMITY = 0.35;
    private static final double WEIGHT_CATEGORY = 0.30;

    public ScoredDestination score(Destination destination, Double distanceKm, List<String> preferredCategories, Set<String> destinationCategories) {
        double ratingScore = 0.5;
        if (destination.getRating() != null) {
            double rating = destination.getRating().doubleValue();
            ratingScore = Math.max(0.0, Math.min(rating / 5.0, 1.0));
        }
        double proximityScore = 0.5;
        if (distanceKm != null) {
            if (distanceKm <= 5) {
                proximityScore = 1.0;
            } else if (distanceKm <= 10) {
                proximityScore = 0.9;
            } else if (distanceKm <= 25) {
                proximityScore = 0.7;
            } else if (distanceKm <= 50) {
                proximityScore = 0.5;
            } else {
                proximityScore = 0.3;
            }
        } else {
            proximityScore = 0.4;
        }
        double categoryScore = 0.3;
        String explanation = "Rated based on quality and proximity";
        boolean hasCategoryMatch = false;
        if (preferredCategories != null && !preferredCategories.isEmpty() && destinationCategories != null && !destinationCategories.isEmpty()) {
            for (String pref : preferredCategories) {
                if (pref == null || pref.isBlank()) {
                    continue;
                }
                String prefNorm = pref.trim().toLowerCase();
                for (String dc : destinationCategories) {
                    if (dc == null) {
                        continue;
                    }
                    String dcNorm = dc.trim().toLowerCase();
                    if (dcNorm.equals(prefNorm) || dcNorm.contains(prefNorm) || prefNorm.contains(dcNorm)) {
                        categoryScore = 1.0;
                        hasCategoryMatch = true;
                        break;
                    }
                }
                if (hasCategoryMatch) {
                    break;
                }
            }
        } else if (preferredCategories != null && !preferredCategories.isEmpty() && destination.getDescription() != null) {
            String desc = destination.getDescription().toLowerCase();
            for (String cat : preferredCategories) {
                if (cat != null && !cat.isBlank() && desc.contains(cat.toLowerCase())) {
                    categoryScore = 0.7;
                    explanation = "Matches interest (description fallback) and proximity/quality";
                    break;
                }
            }
        }
        if (hasCategoryMatch) {
            explanation = "Strong category match with quality and proximity";
        } else if (preferredCategories != null && !preferredCategories.isEmpty() && destinationCategories != null && !destinationCategories.isEmpty() && categoryScore < 0.5) {
            explanation = "No strong category match; ranked by quality and proximity";
        }
        double finalScore = WEIGHT_RATING * ratingScore + WEIGHT_PROXIMITY * proximityScore + WEIGHT_CATEGORY * categoryScore;
        finalScore = Math.min(Math.max(finalScore, 0.0), 1.0);
        return new ScoredDestination(destination, distanceKm, finalScore, explanation);
    }

    public static class ScoredDestination {
        private final Destination destination;
        private final Double distanceKm;
        private final Double score;
        private final String explanation;

        public ScoredDestination(Destination destination, Double distanceKm, Double score, String explanation) {
            this.destination = destination;
            this.distanceKm = distanceKm;
            this.score = score;
            this.explanation = explanation;
        }

        public Destination getDestination() {
            return destination;
        }

        public Double getDistanceKm() {
            return distanceKm;
        }

        public Double getScore() {
            return score;
        }

        public String getExplanation() {
            return explanation;
        }
    }
}
