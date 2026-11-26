package com.tourism.dto.response;

import java.util.List;
import java.util.UUID;

public class ItineraryPlanResponse {
    private List<UUID> orderedDestinationIds;
    private Double totalGeographicDistanceKm;
    private Integer totalVisitDurationMinutes;
    private Integer availableVisitMinutes;
    private String algorithm = "GREEDY";
    private String costSource = "GEOGRAPHIC_DISTANCE_FALLBACK";
    private String status;
    private List<String> warnings;

    public List<UUID> getOrderedDestinationIds() { return orderedDestinationIds; }
    public void setOrderedDestinationIds(List<UUID> v) { this.orderedDestinationIds = v; }
    public Double getTotalGeographicDistanceKm() { return totalGeographicDistanceKm; }
    public void setTotalGeographicDistanceKm(Double v) { this.totalGeographicDistanceKm = v; }
    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String v) { this.algorithm = v; }
    public String getCostSource() { return costSource; }
    public void setCostSource(String v) { this.costSource = v; }
    public Integer getTotalVisitDurationMinutes() { return totalVisitDurationMinutes; }
    public void setTotalVisitDurationMinutes(Integer v) { this.totalVisitDurationMinutes = v; }
    public Integer getAvailableVisitMinutes() { return availableVisitMinutes; }
    public void setAvailableVisitMinutes(Integer v) { this.availableVisitMinutes = v; }
    public void setStatus(String v) { this.status = v; }
    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> v) { this.warnings = v; }
}
