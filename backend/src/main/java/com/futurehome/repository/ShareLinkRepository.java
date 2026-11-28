package com.futurehome.repository;

import com.futurehome.entity.ShareLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ShareLink entity
 */
@Repository
public interface ShareLinkRepository extends JpaRepository<ShareLink, Long> {
    
    /**
     * Find share link by token
     */
    Optional<ShareLink> findByToken(String token);
    
    /**
     * Find share links by customization
     */
    List<ShareLink> findByCustomizationIdOrderByCreatedAtDesc(Long customizationId);
    
    /**
     * Find active (non-expired) share links by customization
     */
    @Query("SELECT sl FROM ShareLink sl WHERE sl.customizationId = :customizationId " +
           "AND sl.expiresAt > :currentTime ORDER BY sl.createdAt DESC")
    List<ShareLink> findActiveShareLinksByCustomization(
        @Param("customizationId") Long customizationId, 
        @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * Find expired share links
     */
    @Query("SELECT sl FROM ShareLink sl WHERE sl.expiresAt <= :currentTime")
    List<ShareLink> findExpiredShareLinks(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * Delete expired share links
     */
    @Modifying
    @Query("DELETE FROM ShareLink sl WHERE sl.expiresAt <= :currentTime")
    void deleteExpiredShareLinks(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * Count share links by customization
     */
    long countByCustomizationId(Long customizationId);
    
    /**
     * Find most accessed share links
     */
    List<ShareLink> findTop10ByOrderByAccessCountDesc();
    
    /**
     * Update access count and last accessed time
     */
    @Modifying
    @Query("UPDATE ShareLink sl SET sl.accessCount = sl.accessCount + 1, " +
           "sl.lastAccessedAt = :accessTime WHERE sl.id = :shareId")
    void recordAccess(@Param("shareId") Long shareId, 
                     @Param("accessTime") LocalDateTime accessTime);
    
    /**
     * Find share links that will expire soon
     */
    @Query("SELECT sl FROM ShareLink sl WHERE sl.expiresAt BETWEEN :currentTime AND :warningTime")
    List<ShareLink> findShareLinksExpiringSoon(
        @Param("currentTime") LocalDateTime currentTime,
        @Param("warningTime") LocalDateTime warningTime);
}