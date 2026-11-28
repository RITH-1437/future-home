package com.futurehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Customization Entity
 * Represents a user's customization of a house
 */
@Entity
@Table(name = "customizations", indexes = {
    @Index(name = "idx_customizations_house_user", columnList = "house_id, user_id"),
    @Index(name = "idx_customizations_user", columnList = "user_id"),
    @Index(name = "idx_customizations_created_at", columnList = "created_at"),
    @Index(name = "idx_customizations_updated_at", columnList = "updated_at")
})
public class Customization {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @Column(name = "house_id", nullable = false)
    private Long houseId;
    
    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @NotBlank
    @Size(min = 1, max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "description", length = 500)
    private String description;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "customization_state", nullable = false, columnDefinition = "json")
    private String customizationState;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "change_history", nullable = false, columnDefinition = "json")
    private String changeHistory;
    
    @NotNull
    @PositiveOrZero
    @Column(name = "total_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "json")
    private String metadata;
    
    @Column(name = "version", nullable = false)
    private String version = "1.0";
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "house_id", insertable = false, updatable = false)
    private House house;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    // Constructors
    public Customization() {}
    
    public Customization(Long houseId, Long userId, String name, String customizationState, 
                        String changeHistory, BigDecimal totalCost) {
        this.houseId = houseId;
        this.userId = userId;
        this.name = name;
        this.customizationState = customizationState;
        this.changeHistory = changeHistory;
        this.totalCost = totalCost;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getHouseId() {
        return houseId;
    }
    
    public void setHouseId(Long houseId) {
        this.houseId = houseId;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCustomizationState() {
        return customizationState;
    }
    
    public void setCustomizationState(String customizationState) {
        this.customizationState = customizationState;
    }
    
    public String getChangeHistory() {
        return changeHistory;
    }
    
    public void setChangeHistory(String changeHistory) {
        this.changeHistory = changeHistory;
    }
    
    public BigDecimal getTotalCost() {
        return totalCost;
    }
    
    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public House getHouse() {
        return house;
    }
    
    public void setHouse(House house) {
        this.house = house;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    @Override
    public String toString() {
        return "Customization{" +
                "id=" + id +
                ", houseId=" + houseId +
                ", userId=" + userId +
                ", name='" + name + '\'' +
                ", totalCost=" + totalCost +
                ", version='" + version + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}