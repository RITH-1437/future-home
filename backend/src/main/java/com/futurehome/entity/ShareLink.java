package com.futurehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * ShareLink Entity
 * Represents a shareable link for customizations
 */
@Entity
@Table(name = "share_links", indexes = {
    @Index(name = "idx_share_links_token", columnList = "token"),
    @Index(name = "idx_share_links_customization", columnList = "customization_id"),
    @Index(name = "idx_share_links_expires_at", columnList = "expires_at")
})
public class ShareLink {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(min = 32, max = 128)
    @Column(name = "token", nullable = false, unique = true, length = 128)
    private String token;
    
    @NotNull
    @Column(name = "customization_id", nullable = false)
    private Long customizationId;
    
    @NotNull
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    
    @Column(name = "access_count", nullable = false)
    private Long accessCount = 0L;
    
    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customization_id", insertable = false, updatable = false)
    private Customization customization;
    
    // Constructors
    public ShareLink() {}
    
    public ShareLink(String token, Long customizationId, LocalDateTime expiresAt) {
        this.token = token;
        this.customizationId = customizationId;
        this.expiresAt = expiresAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public Long getCustomizationId() {
        return customizationId;
    }
    
    public void setCustomizationId(Long customizationId) {
        this.customizationId = customizationId;
    }
    
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public Long getAccessCount() {
        return accessCount;
    }
    
    public void setAccessCount(Long accessCount) {
        this.accessCount = accessCount;
    }
    
    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }
    
    public void setLastAccessedAt(LocalDateTime lastAccessedAt) {
        this.lastAccessedAt = lastAccessedAt;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Customization getCustomization() {
        return customization;
    }
    
    public void setCustomization(Customization customization) {
        this.customization = customization;
    }
    
    // Helper methods
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiresAt);
    }
    
    public void recordAccess() {
        this.accessCount++;
        this.lastAccessedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "ShareLink{" +
                "id=" + id +
                ", token='" + token + '\'' +
                ", customizationId=" + customizationId +
                ", expiresAt=" + expiresAt +
                ", accessCount=" + accessCount +
                ", createdAt=" + createdAt +
                '}';
    }
}