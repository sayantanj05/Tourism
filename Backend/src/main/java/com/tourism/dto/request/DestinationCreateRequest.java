package com.tourism.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class DestinationCreateRequest {
    @NotBlank(message = "mongoId is required")
    @Size(max = 255)
    private String mongoId;

    @NotBlank(message = "name is required")
    @Size(max = 255)
    private String name;

    @DecimalMin(value = "0.0", inclusive = true, message = "basePricePerNight must be non-negative")
    private BigDecimal basePricePerNight;

    private Boolean isAvailable;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal rating;

    @Size(max = 255)
    private String city;

    @Size(max = 255)
    private String country;

    private String description;

    public DestinationCreateRequest() {
    }

    public String getMongoId() {
        return mongoId;
    }

    public void setMongoId(String mongoId) {
        this.mongoId = mongoId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBasePricePerNight() {
        return basePricePerNight;
    }

    public void setBasePricePerNight(BigDecimal basePricePerNight) {
        this.basePricePerNight = basePricePerNight;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
