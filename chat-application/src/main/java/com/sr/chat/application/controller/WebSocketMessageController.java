package com.sr.chat.application.controller;

import java.time.LocalDateTime;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.sr.chat.application.model.ChatMessage;
import com.sr.chat.application.model.MessagePayload;
import com.sr.chat.application.repository.MessageRepository;

/**
 * Controller that handles incoming STOMP messages from clients.
 */
@Controller
public class WebSocketMessageController {

    private final SimpMessagingTemplate messagingTemplate;
    private final MessageRepository messageRepository;

    public WebSocketMessageController(SimpMessagingTemplate messagingTemplate, MessageRepository messageRepository) {
        this.messagingTemplate = messagingTemplate;
        this.messageRepository = messageRepository;
    }

    /**
     * Handles private messages sent by a client.
     * Maps to STOMP destination: /app/private-message
     * @param message The message payload containing sender, receiver, and content (usernames are used).
     */
    @MessageMapping("/private-message")
    public void sendPrivateMessage(MessagePayload message) {

        // 1. Save the message to the database
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSenderUsername(message.getSender());
        chatMessage.setReceiverUsername(message.getReceiver());
        chatMessage.setContent(message.getContent());
        chatMessage.setTimestamp(LocalDateTime.now());
        messageRepository.save(chatMessage);

        // 2. Broadcast the message to the intended receiver's private queue
        // Destination is resolved to: /user/{receiverUsername}/queue/messages
        messagingTemplate.convertAndSendToUser(
                message.getReceiver(),
                "/queue/messages",
                message // Send the original payload to the client
        );
        
        // Also send back to the sender so they can update their own UI immediately
        // Destination is resolved to: /user/{senderUsername}/queue/messages
        messagingTemplate.convertAndSendToUser(
                message.getSender(),
                "/queue/messages",
                message
        );
    }
}
