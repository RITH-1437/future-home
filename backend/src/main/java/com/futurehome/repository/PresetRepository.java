package com.futurehome.repository;

import com.futurehome.entity.Preset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Preset entity
 */
@Repository
public interface PresetRepository extends JpaRepository<Preset, Long> {
    
    /**
     * Find all public presets
     */
    Page<Preset> findByIsPublicTrueOrderByDownloadCountDescCreatedAtDesc(Pageable pageable);
    
    /**
     * Find presets by author
     */
    Page<Preset> findByAuthorIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);
    
    /**
     * Find presets by category
     */
    Page<Preset> findByCategoryAndIsPublicTrueOrderByDownloadCountDescCreatedAtDesc(
        String category, Pageable pageable);
    
    /**
     * Find presets by style
     */
    Page<Preset> findByStyleAndIsPublicTrueOrderByDownloadCountDescCreatedAtDesc(
        String style, Pageable pageable);
    
    /**
     * Find presets by category and style
     */
    Page<Preset> findByCategoryAndStyleAndIsPublicTrueOrderByDownloadCountDescCreatedAtDesc(
        String category, String style, Pageable pageable);
    
    /**
     * Search presets by name
     */
    @Query("SELECT p FROM Preset p WHERE p.isPublic = true AND " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "ORDER BY p.downloadCount DESC, p.createdAt DESC")
    List<Preset> searchPublicPresetsByName(@Param("searchTerm") String searchTerm);
    
    /**
     * Find presets within price range
     */
    List<Preset> findByEstimatedCostBetweenAndIsPublicTrueOrderByEstimatedCostAsc(
        BigDecimal minCost, BigDecimal maxCost);
    
    /**
     * Find top-rated presets
     */
    @Query("SELECT p FROM Preset p WHERE p.isPublic = true AND p.rating IS NOT NULL " +
           "ORDER BY p.rating DESC, p.ratingCount DESC")
    List<Preset> findTopRatedPresets(Pageable pageable);
    
    /**
     * Find most popular presets (by download count)
     */
    List<Preset> findTop10ByIsPublicTrueOrderByDownloadCountDesc();
    
    /**
     * Find user's presets (both public and private)
     */
    @Query("SELECT p FROM Preset p WHERE p.authorId = :authorId OR p.isPublic = true " +
           "ORDER BY p.createdAt DESC")
    List<Preset> findAvailablePresetsForUser(@Param("authorId") Long authorId);
    
    /**
     * Count public presets by category
     */
    long countByCategoryAndIsPublicTrue(String category);
    
    /**
     * Count presets by author
     */
    long countByAuthorId(Long authorId);
    
    /**
     * Find presets by tags (JSON search)
     */
    @Query(value = "SELECT * FROM presets WHERE is_public = true AND " +
                   "JSON_CONTAINS(tags, JSON_QUOTE(:tag)) " +
                   "ORDER BY download_count DESC", nativeQuery = true)
    List<Preset> findByTag(@Param("tag") String tag);
    
    /**
     * Find similar presets by style and category
     */
    @Query("SELECT p FROM Preset p WHERE p.id != :excludeId AND p.isPublic = true AND " +
           "(p.style = :style OR p.category = :category) " +
           "ORDER BY p.downloadCount DESC")
    List<Preset> findSimilarPresets(@Param("excludeId") Long excludeId, 
                                   @Param("style") String style, 
                                   @Param("category") String category, 
                                   Pageable pageable);
    
    /**
     * Increment download count
     */
    @Modifying
    @Query("UPDATE Preset p SET p.downloadCount = p.downloadCount + 1 WHERE p.id = :presetId")
    void incrementDownloadCount(@Param("presetId") Long presetId);
    
    /**
     * Update preset rating
     */
    @Modifying
    @Query("UPDATE Preset p SET p.rating = :rating, p.ratingCount = :ratingCount " +
           "WHERE p.id = :presetId")
    void updateRating(@Param("presetId") Long presetId, 
                     @Param("rating") BigDecimal rating, 
                     @Param("ratingCount") Long ratingCount);
    
    /**
     * Find presets created by user that can be edited
     */
    List<Preset> findByAuthorIdAndIdOrderByUpdatedAtDesc(Long authorId, Long presetId);
}