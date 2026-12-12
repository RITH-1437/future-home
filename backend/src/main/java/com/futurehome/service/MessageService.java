package com.futurehome.service;

import com.futurehome.constant.MessageStatus;
import com.futurehome.dto.CreateMessageRequest;
import com.futurehome.entity.Message;
import com.futurehome.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    public Message createMessage(CreateMessageRequest request) {
        Message message = new Message();
        message.setSenderName(request.getSenderName().trim());
        message.setSenderEmail(request.getSenderEmail().trim().toLowerCase());
        message.setSubject(request.getSubject().trim());
        message.setContent(request.getContent().trim());
        message.setHouseId(request.getHouseId());
        message.setStatus(MessageStatus.PENDING);
        return messageRepository.saveAndFlush(message);
    }

    @Transactional(readOnly = true)
    public List<Message> getMessages(MessageStatus status) {
        if (status == null) {
            return messageRepository.findAllByOrderByCreatedAtDesc();
        }
        return messageRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public Optional<Message> replyToMessage(Long id, String reply) {
        return messageRepository.findById(id).map(message -> {
            message.setReply(reply.trim());
            message.setRepliedAt(LocalDateTime.now());
            message.setStatus(MessageStatus.REPLIED);
            return messageRepository.save(message);
        });
    }

    public Optional<Message> resolveMessage(Long id) {
        return messageRepository.findById(id).map(message -> {
            message.setStatus(MessageStatus.RESOLVED);
            return messageRepository.save(message);
        });
    }
}
