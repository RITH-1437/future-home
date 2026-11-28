package com.futurehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * House Image Entity
 * Represents images associated with a house listing
 */
@Entity
@Table(name = "house_images", indexes = {
    @Index(name = "idx_house_images_house_id", columnList = "house_id"),
    @Index(name = "idx_house_images_primary", columnList = "house_id, is_primary"),
    @Index(name = "idx_house_images_sort", columnList = "house_id, sort_order")
})
public class HouseImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "house_id", nullable = false)
    @NotNull(message = "House is required")
    private House house;

    @NotBlank(message = "Image URL is required")
    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Size(max = 500, message = "Thumbnail URL must not exceed 500 characters")
    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @Size(max = 255, message = "Alt text must not exceed 255 characters")
    @Column(name = "alt_text")
    private String altText;

    @Column(columnDefinition = "TEXT")
    private String caption;

    @Enumerated(EnumType.STRING)
    @Column(name = "image_type", length = 20)
    private ImageType imageType = ImageType.GENERAL;

    @Size(max = 50, message = "Room type must not exceed 50 characters")
    @Column(name = "room_type", length = 50)
    private String roomType;

    @PositiveOrZero(message = "Sort order must be positive")
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "is_primary")
    private Boolean isPrimary = false;

    @PositiveOrZero(message = "Width must be positive")
    private Integer width;

    @PositiveOrZero(message = "Height must be positive")
    private Integer height;

    @PositiveOrZero(message = "File size must be positive")
    @Column(name = "file_size")
    private Integer fileSize;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Enums
    public enum ImageType {
        GENERAL, EXTERIOR, INTERIOR, FLOOR_PLAN, AERIAL, NEIGHBORHOOD
    }

    // Constructors
    public HouseImage() {}

    public HouseImage(House house, String imageUrl, ImageType imageType) {
        this.house = house;
        this.imageUrl = imageUrl;
        this.imageType = imageType;
    }

    public HouseImage(House house, String imageUrl, String altText, ImageType imageType, Boolean isPrimary) {
        this.house = house;
        this.imageUrl = imageUrl;
        this.altText = altText;
        this.imageType = imageType;
        this.isPrimary = isPrimary;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public House getHouse() { return house; }
    public void setHouse(House house) { this.house = house; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }

    public String getAltText() { return altText; }
    public void setAltText(String altText) { this.altText = altText; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public ImageType getImageType() { return imageType; }
    public void setImageType(ImageType imageType) { this.imageType = imageType; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public Boolean getIsPrimary() { return isPrimary; }
    public void setIsPrimary(Boolean isPrimary) { this.isPrimary = isPrimary; }

    public Integer getWidth() { return width; }
    public void setWidth(Integer width) { this.width = width; }

    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }

    public Integer getFileSize() { return fileSize; }
    public void setFileSize(Integer fileSize) { this.fileSize = fileSize; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "HouseImage{" +
                "id=" + id +
                ", imageUrl='" + imageUrl + '\'' +
                ", imageType=" + imageType +
                ", isPrimary=" + isPrimary +
                ", sortOrder=" + sortOrder +
                '}';
    }
}