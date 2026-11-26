package com.tourism.itinerary.planning;

import java.util.UUID;

public class TravelEdge {
    private final UUID fromDestinationId;
    private final UUID toDestinationId;
    private final double travelTimeMinutes;
    private final double travelDistanceKm;

    public TravelEdge(UUID fromDestinationId, UUID toDestinationId, double travelTimeMinutes, double travelDistanceKm) {
        if (travelTimeMinutes < 0 || travelDistanceKm < 0 || !Double.isFinite(travelTimeMinutes) || !Double.isFinite(travelDistanceKm)) {
            throw new IllegalArgumentException("edge weights must be non-negative and finite");
        }
        this.fromDestinationId = fromDestinationId;
        this.toDestinationId = toDestinationId;
        this.travelTimeMinutes = travelTimeMinutes;
        this.travelDistanceKm = travelDistanceKm;
    }

    public UUID getFromDestinationId() { return fromDestinationId; }
    public UUID getToDestinationId() { return toDestinationId; }
    public double getTravelTimeMinutes() { return travelTimeMinutes; }
    public double getTravelDistanceKm() { return travelDistanceKm; }
}
