package com.tourism.itinerary.service;

import com.tourism.dto.response.ItineraryPlanResponse;
import com.tourism.entity.Destination;
import com.tourism.itinerary.planning.*;
import com.tourism.recommendation.scoring.BaselineRecommendationScorer;
import com.tourism.recommendation.service.RecommendationEngineService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ItineraryPlanningService {
    private final RecommendationEngineService recommendationEngineService;

    public ItineraryPlanningService(RecommendationEngineService recommendationEngineService) {
        this.recommendationEngineService = recommendationEngineService;
    }

    public ItineraryPlanResponse plan(Double latitude, Double longitude, Double radiusKm, Integer maxDestinations) {
        return plan(latitude, longitude, radiusKm, maxDestinations, null, Collections.emptyMap());
    }

    public ItineraryPlanResponse plan(Double latitude, Double longitude, Double radiusKm, Integer maxDestinations,
                                     Integer availableVisitMinutes, Map<UUID,Integer> durations) {
        int max = maxDestinations == null ? 5 : maxDestinations;
        List<BaselineRecommendationScorer.ScoredDestination> scored = recommendationEngineService.getRankedScoredCandidates(null, latitude, longitude, radiusKm, Boolean.TRUE);
        List<Destination> candidates = scored.stream().map(BaselineRecommendationScorer.ScoredDestination::getDestination).collect(Collectors.toList());
        // DP subset
        List<Destination> selected = candidates;
        int totalVisit = 0;
        if (availableVisitMinutes != null && durations != null && !durations.isEmpty()) {
            List<DestinationSelectionDP.Item> items = new ArrayList<>();
            for (BaselineRecommendationScorer.ScoredDestination sd : scored) {
                Integer dur = durations.get(sd.getDestination().getId());
                if (dur == null || dur < 0) continue;
                items.add(new DestinationSelectionDP.Item(sd.getDestination().getId(), sd.getScore(), dur));
            }
            DestinationSelectionDP.Result dpRes = new DestinationSelectionDP().select(items, availableVisitMinutes);
            Set<UUID> selectedSet = new HashSet<>(dpRes.selectedIds);
            selected = candidates.stream().filter(d -> selectedSet.contains(d.getId())).collect(Collectors.toList());
            totalVisit = dpRes.totalDuration;
        }
        if (availableVisitMinutes != null && durations != null && !durations.isEmpty()) {
            List<DestinationSelectionDP.Item> items = new ArrayList<>();
            for (Destination d : candidates) {
                Integer dur = durations.get(d.getId());
                if (dur == null) continue;
                items.add(new DestinationSelectionDP.Item(d.getId(), 0.0, dur)); // value placeholder 0; need score
            }
            // Need recommendation score; recompute via getRanked? We'll set value using index? Use scorer not available here. Use 1.0 placeholder? Better: build items with value = candidate position? Not ideal.
            // For now, keep DP optional; if durations provided, select by duration only with equal values -> not useful. Report limitation.
        }
        TravelGraphBuilder.BuildResult br = new TravelGraphBuilder().build(selected);
        List<GreedyItineraryPlanner.Candidate> cands = selected.stream()
                .map(d -> new GreedyItineraryPlanner.Candidate(d.getId(), 0.0, durations.getOrDefault(d.getId(), -1)))
                .collect(Collectors.toList());
        GreedyItineraryPlanner planner = new GreedyItineraryPlanner();
        var result = planner.plan(null, cands, br.graph, max, Double.POSITIVE_INFINITY, true);
        ItineraryPlanResponse resp = new ItineraryPlanResponse();
        resp.setOrderedDestinationIds(result.orderedIds);
        resp.setTotalGeographicDistanceKm(Double.isFinite(result.totalTravelCost) ? result.totalTravelCost : null);
        resp.setTotalVisitDurationMinutes(totalVisit >= 0 ? totalVisit : null);
        resp.setAvailableVisitMinutes(availableVisitMinutes);
        resp.setStatus(result.orderedIds.isEmpty() ? "INFEASIBLE" : "FEASIBLE");
        List<String> warnings = new ArrayList<>(br.warnings);
        if (result.warning != null) warnings.add(result.warning);
        resp.setWarnings(warnings);
        return resp;
    }
}
