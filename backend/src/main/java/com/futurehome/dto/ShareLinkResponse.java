package com.futurehome.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class ShareLinkResponse {
    
    @JsonProperty("shareUrl")
    private String shareUrl;
    
    @JsonProperty("expiresAt")
    private LocalDateTime expiresAt;

    // Default constructor
    public ShareLinkResponse() {}

    public ShareLinkResponse(String shareUrl, LocalDateTime expiresAt) {
        this.shareUrl = shareUrl;
        this.expiresAt = expiresAt;
    }

    // Getters and setters
    public String getShareUrl() {
        return shareUrl;
    }

    public void setShareUrl(String shareUrl) {
        this.shareUrl = shareUrl;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}