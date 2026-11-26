package com.tourism.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "itinerary_days")
public class ItineraryDay {
    @Id
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "itinerary_id")
    private Itinerary itinerary;

    @Column(name = "day_number", nullable = false)
    private Integer dayNumber;

    @Column(name = "weather_forecast_summary")
    private String weatherForecastSummary;

    public ItineraryDay() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Itinerary getItinerary() {
        return itinerary;
    }

    public void setItinerary(Itinerary itinerary) {
        this.itinerary = itinerary;
    }

    public Integer getDayNumber() {
        return dayNumber;
    }

    public void setDayNumber(Integer dayNumber) {
        this.dayNumber = dayNumber;
    }

    public String getWeatherForecastSummary() {
        return weatherForecastSummary;
    }

    public void setWeatherForecastSummary(String weatherForecastSummary) {
        this.weatherForecastSummary = weatherForecastSummary;
    }
}
