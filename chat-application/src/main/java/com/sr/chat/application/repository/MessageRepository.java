package com.sr.chat.application.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sr.chat.application.model.ChatMessage;

/**
 * Repository for ChatMessage persistence.
 */
public interface MessageRepository extends JpaRepository<ChatMessage, Long> {

    /**
     * Finds the chat history between two users (sender and receiver) regardless of
     * who initiated the message, ordered by timestamp.
     */
    @Query("SELECT m FROM ChatMessage m WHERE " +
           "(m.senderUsername = :user1 AND m.receiverUsername = :user2) OR " +
           "(m.senderUsername = :user2 AND m.receiverUsername = :user1) " +
           "ORDER BY m.timestamp ASC")
    List<ChatMessage> findChatHistory(@Param("user1") String user1, @Param("user2") String user2);

    @Query(value = 
        "SELECT DISTINCT sender_username FROM messages WHERE receiver_username = :username " +
        "UNION " +
        "SELECT DISTINCT receiver_username FROM messages WHERE sender_username = :username",
        nativeQuery = true)
    List<String> findUniqueChatPartners(@Param("username") String username);
}

