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
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Preset Entity
 * Represents a customization preset that can be shared and reused
 */
@Entity
@Table(name = "presets", indexes = {
    @Index(name = "idx_presets_author", columnList = "author_id"),
    @Index(name = "idx_presets_category", columnList = "category"),
    @Index(name = "idx_presets_style", columnList = "style"),
    @Index(name = "idx_presets_public", columnList = "is_public"),
    @Index(name = "idx_presets_created_at", columnList = "created_at")
})
public class Preset {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(min = 1, max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "description", length = 500)
    private String description;
    
    @NotBlank
    @Size(min = 1, max = 50)
    @Column(name = "style", nullable = false, length = 50)
    private String style;
    
    @NotBlank
    @Size(min = 1, max = 50)
    @Column(name = "category", nullable = false, length = 50)
    private String category;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", columnDefinition = "json")
    private String tags;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "customizations", nullable = false, columnDefinition = "json")
    private String customizations;
    
    @Column(name = "thumbnail", length = 500)
    private String thumbnail;
    
    @NotNull
    @PositiveOrZero
    @Column(name = "estimated_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedCost = BigDecimal.ZERO;
    
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = false;
    
    @NotNull
    @Column(name = "author_id", nullable = false)
    private Long authorId;
    
    @Column(name = "download_count", nullable = false)
    private Long downloadCount = 0L;
    
    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating;
    
    @Column(name = "rating_count", nullable = false)
    private Long ratingCount = 0L;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", insertable = false, updatable = false)
    private User author;
    
    // Constructors
    public Preset() {}
    
    public Preset(String name, String style, String category, String customizations, 
                 BigDecimal estimatedCost, Long authorId) {
        this.name = name;
        this.style = style;
        this.category = category;
        this.customizations = customizations;
        this.estimatedCost = estimatedCost;
        this.authorId = authorId;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    public String getStyle() {
        return style;
    }
    
    public void setStyle(String style) {
        this.style = style;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getTags() {
        return tags;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public String getCustomizations() {
        return customizations;
    }
    
    public void setCustomizations(String customizations) {
        this.customizations = customizations;
    }
    
    public String getThumbnail() {
        return thumbnail;
    }
    
    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }
    
    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }
    
    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public Long getAuthorId() {
        return authorId;
    }
    
    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }
    
    public Long getDownloadCount() {
        return downloadCount;
    }
    
    public void setDownloadCount(Long downloadCount) {
        this.downloadCount = downloadCount;
    }
    
    public BigDecimal getRating() {
        return rating;
    }
    
    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }
    
    public Long getRatingCount() {
        return ratingCount;
    }
    
    public void setRatingCount(Long ratingCount) {
        this.ratingCount = ratingCount;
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
    
    public User getAuthor() {
        return author;
    }
    
    public void setAuthor(User author) {
        this.author = author;
    }
    
    // Helper methods
    public void incrementDownloadCount() {
        this.downloadCount++;
    }
    
    public void updateRating(BigDecimal newRating) {
        if (this.rating == null) {
            this.rating = newRating;
            this.ratingCount = 1L;
        } else {
            BigDecimal totalRating = this.rating.multiply(BigDecimal.valueOf(this.ratingCount))
                                                .add(newRating);
            this.ratingCount++;
            this.rating = totalRating.divide(BigDecimal.valueOf(this.ratingCount), 2, RoundingMode.HALF_UP);
        }
    }
    
    @Override
    public String toString() {
        return "Preset{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", style='" + style + '\'' +
                ", category='" + category + '\'' +
                ", estimatedCost=" + estimatedCost +
                ", isPublic=" + isPublic +
                ", authorId=" + authorId +
                ", downloadCount=" + downloadCount +
                ", rating=" + rating +
                ", createdAt=" + createdAt +
                '}';
    }
}