package com.futurehome.service;

import com.futurehome.constant.MessageStatus;
import com.futurehome.dto.CreateMessageRequest;
import com.futurehome.entity.Message;
import com.futurehome.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private MessageService messageService;

    @Test
    void createMessageNormalizesInputAndStartsPending() {
        CreateMessageRequest request = new CreateMessageRequest();
        request.setSenderName("  Ada Lovelace  ");
        request.setSenderEmail("  ADA@Example.COM ");
        request.setSubject("  Hello  ");
        request.setContent("  I have a question.  ");

        when(messageRepository.saveAndFlush(any(Message.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        messageService.createMessage(request);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).saveAndFlush(captor.capture());
        Message captured = captor.getValue();

        assertEquals("Ada Lovelace", captured.getSenderName());
        assertEquals("ada@example.com", captured.getSenderEmail());
        assertEquals("Hello", captured.getSubject());
        assertEquals("I have a question.", captured.getContent());
        assertEquals(MessageStatus.PENDING, captured.getStatus());
    }

    @Test
    void replyToMessageMarksItReplied() {
        Message message = new Message();
        message.setId(7L);
        message.setStatus(MessageStatus.PENDING);

        when(messageRepository.findById(7L)).thenReturn(Optional.of(message));
        when(messageRepository.save(message)).thenReturn(message);

        Optional<Message> result = messageService.replyToMessage(7L, "  Thanks for reaching out.  ");

        assertTrue(result.isPresent());
        assertEquals("Thanks for reaching out.", message.getReply());
        assertEquals(MessageStatus.REPLIED, message.getStatus());
        assertNotNull(message.getRepliedAt());
    }

    @Test
    void resolveMessageMarksItResolved() {
        Message message = new Message();
        message.setId(9L);
        message.setStatus(MessageStatus.PENDING);

        when(messageRepository.findById(9L)).thenReturn(Optional.of(message));
        when(messageRepository.save(message)).thenReturn(message);

        Optional<Message> result = messageService.resolveMessage(9L);

        assertTrue(result.isPresent());
        assertEquals(MessageStatus.RESOLVED, message.getStatus());
    }

    @Test
    void replyingToMissingMessageReturnsEmpty() {
        when(messageRepository.findById(404L)).thenReturn(Optional.empty());

        assertTrue(messageService.replyToMessage(404L, "Hello").isEmpty());
        verify(messageRepository, never()).save(any(Message.class));
    }
}
