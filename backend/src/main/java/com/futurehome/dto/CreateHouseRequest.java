package com.futurehome.dto;

import com.futurehome.entity.House;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * House Creation Request DTO
 */
public class CreateHouseRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    private String description;

    @NotNull(message = "Property type is required")
    private House.PropertyType propertyType;

    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Base price must be positive")
    private BigDecimal basePrice;

    private String currency = "USD";

    @NotNull(message = "Number of bedrooms is required")
    @Min(value = 0, message = "Bedrooms must be non-negative")
    private Integer bedrooms;

    @NotNull(message = "Number of bathrooms is required")
    @DecimalMin(value = "0.0", message = "Bathrooms must be non-negative")
    private BigDecimal bathrooms;

    @Min(value = 0, message = "Square feet must be non-negative")
    private Integer squareFeet;

    @DecimalMin(value = "0.0", message = "Lot size must be non-negative")
    private BigDecimal lotSizeAcres;

    private Integer yearBuilt;

    @Min(value = 0, message = "Garage spaces must be non-negative")
    private Integer garageSpaces = 0;

    // Location fields
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String addressLine1;

    @Size(max = 255, message = "Address line 2 must not exceed 255 characters")
    private String addressLine2;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;

    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;

    @NotBlank(message = "Postal code is required")
    @Size(max = 20, message = "Postal code must not exceed 20 characters")
    private String postalCode;

    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private BigDecimal latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private BigDecimal longitude;

    // SEO & Marketing
    @Size(max = 255, message = "Slug must not exceed 255 characters")
    private String slug;

    @Size(max = 255, message = "Meta title must not exceed 255 characters")
    private String metaTitle;

    private String metaDescription;

    private Boolean featured = false;

    // 3D & Media
    private Boolean has3dModel = false;

    @Size(max = 500, message = "Model URL must not exceed 500 characters")
    private String modelUrl;

    @Size(max = 500, message = "Virtual tour URL must not exceed 500 characters")
    private String virtualTourUrl;

    @Size(max = 500, message = "Video tour URL must not exceed 500 characters")
    private String videoTourUrl;

    // Image URLs for initial images
    private List<String> imageUrls;

    // Constructors
    public CreateHouseRequest() {}

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public House.PropertyType getPropertyType() { return propertyType; }
    public void setPropertyType(House.PropertyType propertyType) { this.propertyType = propertyType; }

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

    public Boolean getHas3dModel() { return has3dModel; }
    public void setHas3dModel(Boolean has3dModel) { this.has3dModel = has3dModel; }

    public String getModelUrl() { return modelUrl; }
    public void setModelUrl(String modelUrl) { this.modelUrl = modelUrl; }

    public String getVirtualTourUrl() { return virtualTourUrl; }
    public void setVirtualTourUrl(String virtualTourUrl) { this.virtualTourUrl = virtualTourUrl; }

    public String getVideoTourUrl() { return videoTourUrl; }
    public void setVideoTourUrl(String videoTourUrl) { this.videoTourUrl = videoTourUrl; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }
}