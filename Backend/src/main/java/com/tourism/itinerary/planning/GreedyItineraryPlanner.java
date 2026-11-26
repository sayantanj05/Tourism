package com.tourism.itinerary.planning;

import java.util.*;

public class GreedyItineraryPlanner {
    public static class Candidate {
        public final UUID destinationId;
        public final double recommendationScore;
        public final double visitDurationMinutes; // may be -1 if unknown
        public Candidate(UUID destinationId, double recommendationScore, double visitDurationMinutes) {
            this.destinationId = destinationId; this.recommendationScore = recommendationScore; this.visitDurationMinutes = visitDurationMinutes;
        }
    }

    public static class PlanResult {
        public final List<UUID> orderedIds;
        public final double totalTravelCost;
        public final double totalVisitDuration;
        public final boolean allConstraintsSatisfied;
        public final String warning;
        public PlanResult(List<UUID> orderedIds, double totalTravelCost, double totalVisitDuration, boolean allConstraintsSatisfied, String warning) {
            this.orderedIds = orderedIds; this.totalTravelCost = totalTravelCost; this.totalVisitDuration = totalVisitDuration;
            this.allConstraintsSatisfied = allConstraintsSatisfied; this.warning = warning;
        }
    }

    public PlanResult plan(UUID start, List<Candidate> candidates, TravelGraph graph, int maxDestinations, double availableMinutes, boolean useDistance) {
        Set<UUID> visited = new HashSet<>();
        List<UUID> ordered = new ArrayList<>();
        double totalTravel = 0.0;
        double totalVisit = 0.0;
        UUID current = start;
        boolean durationKnown = candidates.stream().anyMatch(c -> c.visitDurationMinutes >= 0);
        String warning = durationKnown ? null : "visit duration data missing; time constraint not validated";
        boolean constraintsOk = true;
        int count = 0;
        while (count < maxDestinations) {
            Candidate best = null;
            double bestCost = Double.POSITIVE_INFINITY;
            for (Candidate c : candidates) {
                if (visited.contains(c.destinationId)) continue;
                if (ordered.contains(c.destinationId)) continue;
                // compute incremental travel cost from current
                double inc = Double.POSITIVE_INFINITY;
                if (current == null || current.equals(c.destinationId)) {
                    inc = 0.0;
                } else {
                    DijkstraShortestPath.Result r = new DijkstraShortestPath().shortestPath(graph, current, c.destinationId, useDistance);
                    if (!r.path.isEmpty()) inc = r.totalCost;
                }
                if (inc < bestCost || (inc == bestCost && best != null && c.recommendationScore > best.recommendationScore)) {
                    // tie-break by score
                    if (inc < bestCost || (inc == bestCost && (best == null || c.recommendationScore > best.recommendationScore))) {
                        bestCost = inc; best = c;
                    }
                }
            }
            if (best == null || bestCost == Double.POSITIVE_INFINITY) break;
            // time constraint check
            double newVisit = totalVisit + (best.visitDurationMinutes >= 0 ? best.visitDurationMinutes : 0.0);
            double newTravel = totalTravel + bestCost;
            if (durationKnown && newVisit + newTravel > availableMinutes) { constraintsOk = false; break; }
            visited.add(best.destinationId);
            ordered.add(best.destinationId);
            totalTravel = newTravel;
            totalVisit = newVisit;
            current = best.destinationId;
            count++;
        }
        return new PlanResult(ordered, totalTravel, totalVisit, constraintsOk, warning);
    }
}
