package com.tourism.evaluation;

import java.util.*;

public class RobustnessEvaluationResult {
    public String scenario;
    public int candidateCount;
    public int eligibleCount;
    public int selectedCount;
    public boolean recommendationGenerated;
    public boolean routeFeasible;
    public String openingHoursStatus = "UNKNOWN";
    public double candidateRetentionRate;
    public double topKOverlap;
    public Double geographicDistanceKm;
    public int totalVisitDuration;
    public long runtimeMs;
    public List<String> warnings = new ArrayList<>();
}
