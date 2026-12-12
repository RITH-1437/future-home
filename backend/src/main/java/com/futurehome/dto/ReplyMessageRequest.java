package com.futurehome.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload for an administrator reply to a customer message.
 */
public class ReplyMessageRequest {

    @NotBlank(message = "Reply is required")
    @Size(max = 5000, message = "Reply must not exceed 5000 characters")
    private String reply;

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }
}
