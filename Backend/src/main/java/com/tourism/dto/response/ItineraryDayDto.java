package com.tourism.dto.response;

import java.util.List;
import java.util.UUID;

public class ItineraryDayDto {
    private UUID dayId;
    private Integer dayNumber;
    private List<ItineraryActivityDto> activities;

    public ItineraryDayDto() {
    }

    public UUID getDayId() {
        return dayId;
    }

    public void setDayId(UUID dayId) {
        this.dayId = dayId;
    }

    public Integer getDayNumber() {
        return dayNumber;
    }

    public void setDayNumber(Integer dayNumber) {
        this.dayNumber = dayNumber;
    }

    public List<ItineraryActivityDto> getActivities() {
        return activities;
    }

    public void setActivities(List<ItineraryActivityDto> activities) {
        this.activities = activities;
    }
}
