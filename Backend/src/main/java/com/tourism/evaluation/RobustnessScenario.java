package com.tourism.evaluation;

import java.util.*;

public class RobustnessScenario {
    public final String name;
    public final List<UUID> candidateIds;
    public final Map<UUID, Double> scores;
    public final Map<UUID, Double[]> coords; // lon,lat or null
    public final Map<UUID, Integer> durations;
    public RobustnessScenario(String name, List<UUID> candidateIds, Map<UUID, Double> scores, Map<UUID, Double[]> coords, Map<UUID, Integer> durations) {
        this.name=name; this.candidateIds=candidateIds; this.scores=scores; this.coords=coords; this.durations=durations;
    }
}
