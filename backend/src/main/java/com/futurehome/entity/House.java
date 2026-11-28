package com.futurehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * House Entity
 * Represents a property listing in the system
 */
@Entity
@Table(name = "houses", indexes = {
    @Index(name = "idx_houses_status", columnList = "status"),
    @Index(name = "idx_houses_property_type", columnList = "property_type"),
    @Index(name = "idx_houses_price", columnList = "base_price"),
    @Index(name = "idx_houses_location", columnList = "city, state"),
    @Index(name = "idx_houses_bedrooms", columnList = "bedrooms"),
    @Index(name = "idx_houses_created_at", columnList = "created_at"),
    @Index(name = "idx_houses_featured", columnList = "featured, featured_until")
})
public class House {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 36)
    private UUID uuid = UUID.randomUUID();

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false, length = 50)
    @NotNull(message = "Property type is required")
    private PropertyType propertyType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HouseStatus status = HouseStatus.AVAILABLE;

    @NotNull(message = "Base price is required")
    @PositiveOrZero(message = "Base price must be positive")
    @Column(name = "base_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal basePrice;

    @Column(length = 3)
    private String currency = "USD";

    @NotNull(message = "Number of bedrooms is required")
    @PositiveOrZero(message = "Bedrooms must be positive")
    @Column(nullable = false)
    private Integer bedrooms;

    @NotNull(message = "Number of bathrooms is required")
    @PositiveOrZero(message = "Bathrooms must be positive")
    @Column(nullable = false, precision = 3, scale = 1)
    private BigDecimal bathrooms;

    @PositiveOrZero(message = "Square feet must be positive")
    @Column(name = "square_feet")
    private Integer squareFeet;

    @PositiveOrZero(message = "Lot size must be positive")
    @Column(name = "lot_size_acres", precision = 8, scale = 4)
    private BigDecimal lotSizeAcres;

    @Column(name = "year_built")
    private Integer yearBuilt;

    @PositiveOrZero(message = "Garage spaces must be positive")
    @Column(name = "garage_spaces")
    private Integer garageSpaces = 0;

    // Location fields
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    @Column(name = "address_line1", nullable = false)
    private String addressLine1;

    @Size(max = 255, message = "Address line 2 must not exceed 255 characters")
    @Column(name = "address_line2")
    private String addressLine2;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must not exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String state;

    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country must not exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String country;

    @NotBlank(message = "Postal code is required")
    @Size(max = 20, message = "Postal code must not exceed 20 characters")
    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    // SEO & Marketing
    @Size(max = 255, message = "Slug must not exceed 255 characters")
    @Column(unique = true)
    private String slug;

    @Size(max = 255, message = "Meta title must not exceed 255 characters")
    @Column(name = "meta_title")
    private String metaTitle;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @Column(nullable = false)
    private Boolean featured = false;

    @Column(name = "featured_until")
    private LocalDateTime featuredUntil;

    // 3D & Media
    @Column(name = "has_3d_model")
    private Boolean has3dModel = false;

    @Size(max = 500, message = "Model URL must not exceed 500 characters")
    @Column(name = "model_url", length = 500)
    private String modelUrl;

    @Size(max = 500, message = "Virtual tour URL must not exceed 500 characters")
    @Column(name = "virtual_tour_url", length = 500)
    private String virtualTourUrl;

    @Size(max = 500, message = "Video tour URL must not exceed 500 characters")
    @Column(name = "video_tour_url", length = 500)
    private String videoTourUrl;

    // Analytics
    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "favorite_count")
    private Integer favoriteCount = 0;

    @Column(name = "inquiry_count")
    private Integer inquiryCount = 0;

    // Relationships
    @OneToMany(mappedBy = "house", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<HouseImage> images = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    // Audit fields
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // Enums
    public enum PropertyType {
        VILLA, CONDO, TOWNHOUSE, APARTMENT, SINGLE_FAMILY, DUPLEX, STUDIO
    }

    public enum HouseStatus {
        DRAFT, AVAILABLE, PENDING, SOLD, UNAVAILABLE
    }

    // Constructors
    public House() {}

    public House(String title, PropertyType propertyType, BigDecimal basePrice, 
                 Integer bedrooms, BigDecimal bathrooms, String addressLine1, 
                 String city, String state, String country, String postalCode) {
        this.title = title;
        this.propertyType = propertyType;
        this.basePrice = basePrice;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.addressLine1 = addressLine1;
        this.city = city;
        this.state = state;
        this.country = country;
        this.postalCode = postalCode;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UUID getUuid() { return uuid; }
    public void setUuid(UUID uuid) { this.uuid = uuid; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public PropertyType getPropertyType() { return propertyType; }
    public void setPropertyType(PropertyType propertyType) { this.propertyType = propertyType; }

    public HouseStatus getStatus() { return status; }
    public void setStatus(HouseStatus status) { this.status = status; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Integer getBedrooms() { return bedrooms; }
    public void setBedrooms(Integer bedrooms) { this.bedrooms = bedrooms; }

    public BigDecimal getBathrooms() { return bathrooms; }
    public void setBathrooms(BigDecimal bathrooms) { this.bathrooms = bathrooms; }

    public Integer getSquareFeet() { return squareFeet; }
    public void setSquareFeet(Integer squareFeet) { this.squareFeet = squareFeet; }

    public BigDecimal getLotSizeAcres() { return lotSizeAcres; }
    public void setLotSizeAcres(BigDecimal lotSizeAcres) { this.lotSizeAcres = lotSizeAcres; }

    public Integer getYearBuilt() { return yearBuilt; }
    public void setYearBuilt(Integer yearBuilt) { this.yearBuilt = yearBuilt; }

    public Integer getGarageSpaces() { return garageSpaces; }
    public void setGarageSpaces(Integer garageSpaces) { this.garageSpaces = garageSpaces; }

    public String getAddressLine1() { return addressLine1; }
    public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }

    public String getAddressLine2() { return addressLine2; }
    public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getMetaTitle() { return metaTitle; }
    public void setMetaTitle(String metaTitle) { this.metaTitle = metaTitle; }

    public String getMetaDescription() { return metaDescription; }
    public void setMetaDescription(String metaDescription) { this.metaDescription = metaDescription; }

    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }

    public LocalDateTime getFeaturedUntil() { return featuredUntil; }
    public void setFeaturedUntil(LocalDateTime featuredUntil) { this.featuredUntil = featuredUntil; }

    public Boolean getHas3dModel() { return has3dModel; }
    public void setHas3dModel(Boolean has3dModel) { this.has3dModel = has3dModel; }

    public String getModelUrl() { return modelUrl; }
    public void setModelUrl(String modelUrl) { this.modelUrl = modelUrl; }

    public String getVirtualTourUrl() { return virtualTourUrl; }
    public void setVirtualTourUrl(String virtualTourUrl) { this.virtualTourUrl = virtualTourUrl; }

    public String getVideoTourUrl() { return videoTourUrl; }
    public void setVideoTourUrl(String videoTourUrl) { this.videoTourUrl = videoTourUrl; }

    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }

    public Integer getFavoriteCount() { return favoriteCount; }
    public void setFavoriteCount(Integer favoriteCount) { this.favoriteCount = favoriteCount; }

    public Integer getInquiryCount() { return inquiryCount; }
    public void setInquiryCount(Integer inquiryCount) { this.inquiryCount = inquiryCount; }

    public List<HouseImage> getImages() { return images; }
    public void setImages(List<HouseImage> images) { this.images = images; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    // Helper methods
    public void incrementViewCount() {
        this.viewCount = (this.viewCount == null ? 0 : this.viewCount) + 1;
    }

    public void incrementFavoriteCount() {
        this.favoriteCount = (this.favoriteCount == null ? 0 : this.favoriteCount) + 1;
    }

    public void decrementFavoriteCount() {
        this.favoriteCount = Math.max(0, (this.favoriteCount == null ? 0 : this.favoriteCount) - 1);
    }

    public void incrementInquiryCount() {
        this.inquiryCount = (this.inquiryCount == null ? 0 : this.inquiryCount) + 1;
    }

    public String getFullAddress() {
        StringBuilder address = new StringBuilder(addressLine1);
        if (addressLine2 != null && !addressLine2.trim().isEmpty()) {
            address.append(", ").append(addressLine2);
        }
        address.append(", ").append(city)
               .append(", ").append(state)
               .append(" ").append(postalCode)
               .append(", ").append(country);
        return address.toString();
    }

    public boolean isAvailable() {
        return status == HouseStatus.AVAILABLE;
    }

    public boolean isFeatured() {
        return featured && (featuredUntil == null || featuredUntil.isAfter(LocalDateTime.now()));
    }

    @Override
    public String toString() {
        return "House{" +
                "id=" + id +
                ", uuid=" + uuid +
                ", title='" + title + '\'' +
                ", propertyType=" + propertyType +
                ", status=" + status +
                ", basePrice=" + basePrice +
                ", bedrooms=" + bedrooms +
                ", bathrooms=" + bathrooms +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                '}';
    }
}