package com.tourism.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "user_preferences")
public class UserPreferenceEntity {
    @Id
    @Column(name = "user_id")
    private String userId;

    @Column(name = "preferred_categories", columnDefinition = "text[]")
    private String[] preferredCategories;

    @Column(name = "budget_tier")
    private String budgetTier;

    @Column(name = "last_updated_at")
    private OffsetDateTime lastUpdatedAt;

    public UserPreferenceEntity() {
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String[] getPreferredCategories() {
        return preferredCategories;
    }

    public void setPreferredCategories(String[] preferredCategories) {
        this.preferredCategories = preferredCategories;
    }

    public String getBudgetTier() {
        return budgetTier;
    }

    public void setBudgetTier(String budgetTier) {
        this.budgetTier = budgetTier;
    }

    public OffsetDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(OffsetDateTime lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }
}
