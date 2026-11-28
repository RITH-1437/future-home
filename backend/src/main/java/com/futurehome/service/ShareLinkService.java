package com.futurehome.service;

import com.futurehome.dto.ShareLinkResponse;
import com.futurehome.entity.Customization;
import java.util.Optional;

public interface ShareLinkService {
    
    /**
     * Create a shareable link for a customization
     */
    ShareLinkResponse createShareLink(Long customizationId, Long userId, Integer expiresInDays);
    
    /**
     * Get customization by share token
     */
    Optional<Customization> getSharedCustomization(String token);
    
    /**
     * Validate share token and check expiration
     */
    boolean isValidShareToken(String token);
    
    /**
     * Delete expired share links (cleanup job)
     */
    int cleanupExpiredLinks();
}