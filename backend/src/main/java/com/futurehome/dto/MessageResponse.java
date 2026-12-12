package com.futurehome.dto;

import com.futurehome.entity.Message;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Serialized message returned to the contact form and admin inbox.
 */
public class MessageResponse {

    private Long id;
    private String senderName;
    private String senderEmail;
    private String subject;
    private String content;
    private String status;
    private Long houseId;
    private String reply;
    private LocalDateTime repliedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MessageResponse() {
    }

    public static MessageResponse from(Message message) {
        MessageResponse response = new MessageResponse();
        response.id = message.getId();
        response.senderName = message.getSenderName();
        response.senderEmail = message.getSenderEmail();
        response.subject = message.getSubject();
        response.content = message.getContent();
        response.status = message.getStatus() == null
                ? null
                : message.getStatus().name().toLowerCase(Locale.ROOT);
        response.houseId = message.getHouseId();
        response.reply = message.getReply();
        response.repliedAt = message.getRepliedAt();
        response.createdAt = message.getCreatedAt();
        response.updatedAt = message.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public String getSubject() {
        return subject;
    }

    public String getContent() {
        return content;
    }

    public String getStatus() {
        return status;
    }

    public Long getHouseId() {
        return houseId;
    }

    public String getReply() {
        return reply;
    }

    public LocalDateTime getRepliedAt() {
        return repliedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
