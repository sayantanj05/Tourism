package com.tourism.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ItineraryPlanRequest {
    @NotNull
    private Double latitude;
    @NotNull
    private Double longitude;
    private Double radiusKm;
    @Min(1) @Max(50)
    private Integer maxDestinations;

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public Double getRadiusKm() { return radiusKm; }
    public void setRadiusKm(Double radiusKm) { this.radiusKm = radiusKm; }
    public Integer getMaxDestinations() { return maxDestinations; }
    public void setMaxDestinations(Integer maxDestinations) { this.maxDestinations = maxDestinations; }
}
