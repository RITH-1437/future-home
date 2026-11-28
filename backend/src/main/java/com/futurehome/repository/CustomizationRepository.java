package com.futurehome.repository;

import com.futurehome.entity.Customization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Customization entity
 */
@Repository
public interface CustomizationRepository extends JpaRepository<Customization, Long> {
    
    /**
     * Find the latest customization for a specific house and user
     */
    Optional<Customization> findFirstByHouseIdAndUserIdAndIsActiveTrueOrderByUpdatedAtDesc(
        Long houseId, Long userId);
    
    /**
     * Find the most recent customization for a house and user (without pagination)
     */
    Optional<Customization> findTopByHouseIdAndUserIdOrderByUpdatedAtDesc(Long houseId, Long userId);
    
    /**
     * Find customization by house and user (single result)
     */
    Optional<Customization> findByHouseIdAndUserId(Long houseId, Long userId);
    
    /**
     * Find all customizations for a user
     */
    Page<Customization> findByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(
        Long userId, Pageable pageable);
    
    /**
     * Find all customizations for a user (without pagination)
     */
    List<Customization> findByUserIdOrderByUpdatedAtDesc(Long userId);
    
    /**
     * Find all customizations for a house
     */
    Page<Customization> findByHouseIdAndIsActiveTrueOrderByUpdatedAtDesc(
        Long houseId, Pageable pageable);
    
    /**
     * Find customizations by user and house
     */
    List<Customization> findByHouseIdAndUserIdAndIsActiveTrueOrderByUpdatedAtDesc(
        Long houseId, Long userId);
    
    /**
     * Count customizations for a user
     */
    long countByUserIdAndIsActiveTrue(Long userId);
    
    /**
     * Count customizations for a house
     */
    long countByHouseIdAndIsActiveTrue(Long houseId);
    
    /**
     * Find customizations created within a date range
     */
    List<Customization> findByCreatedAtBetweenAndIsActiveTrue(
        LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find customizations with total cost greater than specified amount
     */
    List<Customization> findByTotalCostGreaterThanAndIsActiveTrueOrderByTotalCostDesc(
        java.math.BigDecimal minCost);
    
    /**
     * Find recent customizations by user
     */
    @Query("SELECT c FROM Customization c WHERE c.userId = :userId AND c.isActive = true " +
           "ORDER BY c.updatedAt DESC")
    List<Customization> findRecentCustomizationsByUser(
        @Param("userId") Long userId, Pageable pageable);
    
    /**
     * Find popular customizations (most recently updated)
     */
    @Query("SELECT c FROM Customization c WHERE c.isActive = true " +
           "ORDER BY c.updatedAt DESC")
    List<Customization> findPopularCustomizations(Pageable pageable);
    
    /**
     * Search customizations by name
     */
    @Query("SELECT c FROM Customization c WHERE c.isActive = true AND " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "ORDER BY c.updatedAt DESC")
    List<Customization> searchByName(@Param("searchTerm") String searchTerm);
    
    /**
     * Find customizations by version
     */
    List<Customization> findByVersionAndIsActiveTrueOrderByUpdatedAtDesc(String version);
    
    /**
     * Delete (soft delete) customizations older than specified date
     */
    @Query("UPDATE Customization c SET c.isActive = false WHERE c.updatedAt < :cutoffDate")
    void softDeleteOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);
}