package com.tourism.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "itineraries")
public class Itinerary {
    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "creator_id")
    private String creatorId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "total_budget")
    private java.math.BigDecimal totalBudget;

    @Column(name = "is_public")
    private Boolean isPublic;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "status")
    private String status;

    public Itinerary() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public java.math.BigDecimal getTotalBudget() {
        return totalBudget;
    }

    public void setTotalBudget(java.math.BigDecimal totalBudget) {
        this.totalBudget = totalBudget;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
