package com.tourism.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.UUID;

public class ItineraryCreateRequest {
    private String userId;

    @NotBlank(message = "title is required")
    private String title;

    @Positive(message = "days must be positive")
    private Integer days;

    @NotEmpty(message = "destinationIds are required")
    private List<UUID> destinationIds;

    public ItineraryCreateRequest() {
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getDays() {
        return days;
    }

    public void setDays(Integer days) {
        this.days = days;
    }

    public List<UUID> getDestinationIds() {
        return destinationIds;
    }

    public void setDestinationIds(List<UUID> destinationIds) {
        this.destinationIds = destinationIds;
    }
}
