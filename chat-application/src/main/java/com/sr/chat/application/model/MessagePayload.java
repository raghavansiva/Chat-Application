package com.sr.chat.application.model;

import java.time.LocalDateTime;

/**
 * DTO used for sending messages over WebSocket and displaying in the frontend.
 * Mirrors the structure required by the UI.
 */
public class MessagePayload {
    private String sender;
    private String receiver;
    private String content;
    private LocalDateTime timestamp = LocalDateTime.now();

    // Constructors
    public MessagePayload() {}

    public MessagePayload(String sender, String receiver, String content) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
    }

    // Static conversion method from JPA Entity to DTO
    public static MessagePayload fromChatMessage(ChatMessage chatMessage) {
        MessagePayload payload = new MessagePayload();
        payload.setSender(chatMessage.getSenderUsername());
        payload.setReceiver(chatMessage.getReceiverUsername());
        payload.setContent(chatMessage.getContent());
        payload.setTimestamp(chatMessage.getTimestamp());
        return payload;
    }

    // Getters and Setters

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
