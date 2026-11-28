package com.futurehome.repository;

import com.futurehome.entity.House;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * House Repository
 * Data access layer for House entity
 */
@Repository
public interface HouseRepository extends JpaRepository<House, Long> {

    // Find by UUID
    Optional<House> findByUuid(UUID uuid);

    // Find by slug
    Optional<House> findBySlug(String slug);

    // Find available houses
    @Query("SELECT h FROM House h WHERE h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    Page<House> findAvailableHouses(Pageable pageable);

    // Find by property type
    @Query("SELECT h FROM House h WHERE h.propertyType = :propertyType AND h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    Page<House> findByPropertyType(@Param("propertyType") House.PropertyType propertyType, Pageable pageable);

    // Find by location
    @Query("SELECT h FROM House h WHERE " +
           "(:city IS NULL OR LOWER(h.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:state IS NULL OR LOWER(h.state) LIKE LOWER(CONCAT('%', :state, '%'))) AND " +
           "h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    Page<House> findByLocation(@Param("city") String city, @Param("state") String state, Pageable pageable);

    // Find by price range
    @Query("SELECT h FROM House h WHERE " +
           "h.basePrice >= :minPrice AND h.basePrice <= :maxPrice AND " +
           "h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    Page<House> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice, Pageable pageable);

    // Find by bedrooms and bathrooms
    @Query("SELECT h FROM House h WHERE " +
           "(:bedrooms IS NULL OR h.bedrooms >= :bedrooms) AND " +
           "(:bathrooms IS NULL OR h.bathrooms >= :bathrooms) AND " +
           "h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    Page<House> findByBedroomsBathrooms(@Param("bedrooms") Integer bedrooms, @Param("bathrooms") BigDecimal bathrooms, Pageable pageable);

    // Advanced search
    @Query("SELECT h FROM House h WHERE " +
           "(:propertyType IS NULL OR h.propertyType = :propertyType) AND " +
           "(:minPrice IS NULL OR h.basePrice >= :minPrice) AND " +
           "(:maxPrice IS NULL OR h.basePrice <= :maxPrice) AND " +
           "(:bedrooms IS NULL OR h.bedrooms >= :bedrooms) AND " +
           "(:bathrooms IS NULL OR h.bathrooms >= :bathrooms) AND " +
           "(:city IS NULL OR LOWER(h.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:state IS NULL OR LOWER(h.state) LIKE LOWER(CONCAT('%', :state, '%'))) AND " +
           "(:minSquareFeet IS NULL OR h.squareFeet >= :minSquareFeet) AND " +
           "(:maxSquareFeet IS NULL OR h.squareFeet <= :maxSquareFeet) AND " +
           "h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    Page<House> findWithFilters(
        @Param("propertyType") House.PropertyType propertyType,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("bedrooms") Integer bedrooms,
        @Param("bathrooms") BigDecimal bathrooms,
        @Param("city") String city,
        @Param("state") String state,
        @Param("minSquareFeet") Integer minSquareFeet,
        @Param("maxSquareFeet") Integer maxSquareFeet,
        Pageable pageable
    );

    // Find featured houses
    @Query("SELECT h FROM House h WHERE " +
           "h.featured = true AND " +
           "(h.featuredUntil IS NULL OR h.featuredUntil > :currentTime) AND " +
           "h.status = 'AVAILABLE' AND h.deletedAt IS NULL " +
           "ORDER BY h.createdAt DESC")
    List<House> findFeaturedHouses(@Param("currentTime") LocalDateTime currentTime, Pageable pageable);

    // Find similar houses (same property type, similar price range, same location)
    @Query("SELECT h FROM House h WHERE " +
           "h.id != :excludeId AND " +
           "h.propertyType = :propertyType AND " +
           "h.basePrice BETWEEN :minPrice AND :maxPrice AND " +
           "(LOWER(h.city) = LOWER(:city) OR LOWER(h.state) = LOWER(:state)) AND " +
           "h.status = 'AVAILABLE' AND h.deletedAt IS NULL " +
           "ORDER BY h.createdAt DESC")
    List<House> findSimilarHouses(
        @Param("excludeId") Long excludeId,
        @Param("propertyType") House.PropertyType propertyType,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("city") String city,
        @Param("state") String state,
        Pageable pageable
    );

    // Search by text (title, description, address)
    @Query("SELECT h FROM House h WHERE " +
           "(LOWER(h.title) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(h.description) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(h.addressLine1) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(h.city) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(h.state) LIKE LOWER(CONCAT('%', :searchText, '%'))) AND " +
           "h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    Page<House> searchByText(@Param("searchText") String searchText, Pageable pageable);

    // Find recently added houses
    @Query("SELECT h FROM House h WHERE " +
           "h.createdAt >= :sinceDate AND " +
           "h.status = 'AVAILABLE' AND h.deletedAt IS NULL " +
           "ORDER BY h.createdAt DESC")
    List<House> findRecentHouses(@Param("sinceDate") LocalDateTime sinceDate, Pageable pageable);

    // Find houses with 3D models
    @Query("SELECT h FROM House h WHERE " +
           "h.has3dModel = true AND " +
           "h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    Page<House> findHousesWith3D(Pageable pageable);

    // Count houses by status
    @Query("SELECT COUNT(h) FROM House h WHERE h.status = :status AND h.deletedAt IS NULL")
    long countByStatus(@Param("status") House.HouseStatus status);

    // Count houses by property type
    @Query("SELECT COUNT(h) FROM House h WHERE h.propertyType = :propertyType AND h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    long countByPropertyType(@Param("propertyType") House.PropertyType propertyType);

    // Find houses by created by user
    @Query("SELECT h FROM House h WHERE h.createdBy.id = :userId AND h.deletedAt IS NULL")
    Page<House> findByCreatedBy(@Param("userId") Long userId, Pageable pageable);

    // Price statistics
    @Query("SELECT MIN(h.basePrice) FROM House h WHERE h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    BigDecimal findMinPrice();

    @Query("SELECT MAX(h.basePrice) FROM House h WHERE h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    BigDecimal findMaxPrice();

    @Query("SELECT AVG(h.basePrice) FROM House h WHERE h.status = 'AVAILABLE' AND h.deletedAt IS NULL")
    BigDecimal findAveragePrice();

    // Update view count
    @Modifying
    @Transactional
    @Query("UPDATE House h SET h.viewCount = h.viewCount + 1 WHERE h.id = :houseId")
    void incrementViewCount(@Param("houseId") Long houseId);

    // Soft delete
    @Modifying
    @Transactional
    @Query("UPDATE House h SET h.deletedAt = :deletedAt WHERE h.id = :houseId")
    void softDelete(@Param("houseId") Long houseId, @Param("deletedAt") LocalDateTime deletedAt);
}
