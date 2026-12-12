package com.futurehome.controller;

import com.futurehome.constant.MessageStatus;
import com.futurehome.dto.ApiResponse;
import com.futurehome.dto.CreateMessageRequest;
import com.futurehome.dto.MessageResponse;
import com.futurehome.dto.ReplyMessageRequest;
import com.futurehome.entity.Message;
import com.futurehome.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contact message endpoints.
 *
 * POST /messages is public so visitors can use the contact form.
 * All /admin/messages endpoints are restricted to administrators by SecurityConfig.
 */
@RestController
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping("/messages")
    public ResponseEntity<ApiResponse<MessageResponse>> createMessage(
            @Valid @RequestBody CreateMessageRequest request) {
        Message message = messageService.createMessage(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, MessageResponse.from(message), "Message sent successfully"));
    }

    @GetMapping("/admin/messages")
    public ResponseEntity<ApiResponse<List<MessageResponse>>> getMessages(
            @RequestParam(required = false) MessageStatus status) {
        List<MessageResponse> messages = messageService.getMessages(status).stream()
                .map(MessageResponse::from)
                .toList();
        return ResponseEntity.ok(new ApiResponse<>(true, messages, null));
    }

    @PatchMapping("/admin/messages/{id}/reply")
    public ResponseEntity<ApiResponse<MessageResponse>> replyToMessage(
            @PathVariable Long id,
            @Valid @RequestBody ReplyMessageRequest request) {
        return messageService.replyToMessage(id, request.getReply())
                .map(message -> ResponseEntity.ok(
                        new ApiResponse<>(true, MessageResponse.from(message), "Reply saved")))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<MessageResponse>(false, null, "Message not found")));
    }

    @PatchMapping("/admin/messages/{id}/resolve")
    public ResponseEntity<ApiResponse<MessageResponse>> resolveMessage(@PathVariable Long id) {
        return messageService.resolveMessage(id)
                .map(message -> ResponseEntity.ok(
                        new ApiResponse<>(true, MessageResponse.from(message), "Message resolved")))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<MessageResponse>(false, null, "Message not found")));
    }
}
