package com.futurehome.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

public class ShareLinkRequest {
    
    @Min(value = 1, message = "Expires in must be at least 1 day")
    @Max(value = 365, message = "Expires in must be at most 365 days")
    private Integer expiresIn = 30;

    // Default constructor
    public ShareLinkRequest() {}

    // Getters and setters
    public Integer getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Integer expiresIn) {
        this.expiresIn = expiresIn;
    }
}