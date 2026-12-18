package com.futurehome.service.impl;

import com.futurehome.dto.ShareLinkResponse;
import com.futurehome.entity.ShareLink;
import com.futurehome.entity.Customization;
import com.futurehome.repository.ShareLinkRepository;
import com.futurehome.repository.CustomizationRepository;
import com.futurehome.service.ShareLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ShareLinkServiceImpl implements ShareLinkService {

    @Autowired
    private ShareLinkRepository shareLinkRepository;

    @Autowired
    private CustomizationRepository customizationRepository;

    @Override
    public ShareLinkResponse createShareLink(Long customizationId, Long userId, Integer expiresInDays) {
        // Validate customization exists and belongs to the requesting user
        Optional<Customization> customization = customizationRepository.findById(customizationId);
        if (customization.isEmpty() || !customization.get().getUserId().equals(userId)) {
            return null;
        }

        // Generate unique share token
        String shareToken = UUID.randomUUID().toString().replace("-", "");
        
        // Ensure token is unique
        while (shareLinkRepository.findByToken(shareToken).isPresent()) {
            shareToken = UUID.randomUUID().toString().replace("-", "");
        }

        // Set expiration date (default 30 days if not provided)
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(expiresInDays != null ? expiresInDays : 30);

        ShareLink shareLink = new ShareLink();
        shareLink.setToken(shareToken);
        shareLink.setCustomizationId(customizationId);
        shareLink.setExpiresAt(expiresAt);
        shareLink.setAccessCount(0L);

        ShareLink savedLink = shareLinkRepository.save(shareLink);
        return convertToResponse(savedLink);
    }

    @Override
    public Optional<Customization> getSharedCustomization(String token) {
        Optional<ShareLink> shareLink = shareLinkRepository.findByToken(token);
        if (shareLink.isPresent()) {
            ShareLink link = shareLink.get();
            
            // Check if link has expired
            if (link.isExpired()) {
                return Optional.empty();
            }
            
            // Record access
            link.recordAccess();
            shareLinkRepository.save(link);
            
            // Get the customization
            return customizationRepository.findById(link.getCustomizationId());
        }
        return Optional.empty();
    }

    @Override
    public boolean isValidShareToken(String token) {
        Optional<ShareLink> shareLink = shareLinkRepository.findByToken(token);
        if (!shareLink.isPresent()) {
            return false;
        }

        ShareLink link = shareLink.get();
        return !link.isExpired();
    }

    @Override
    public int cleanupExpiredLinks() {
        // Get expired links count before deletion
        int expiredCount = shareLinkRepository.findExpiredShareLinks(LocalDateTime.now()).size();
        
        // Delete expired links
        shareLinkRepository.deleteExpiredShareLinks(LocalDateTime.now());
        
        return expiredCount;
    }

    private ShareLinkResponse convertToResponse(ShareLink shareLink) {
        // Generate full share URL (this could be configurable via properties)
        String shareUrl = "https://futurehome.com/share/" + shareLink.getToken();
        
        return new ShareLinkResponse(shareUrl, shareLink.getExpiresAt());
    }
}