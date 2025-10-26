package com.sr.chat.application.controller;

import java.util.*;
import java.util.stream.Collectors;

//import org.apache.catalina.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sr.chat.application.model.ChatMessage;
import com.sr.chat.application.model.User;
import com.sr.chat.application.model.MessagePayload;
import com.sr.chat.application.repository.MessageRepository;
import com.sr.chat.application.repository.UserRepository;

/**
 * Controller for fetching chat message history via REST API.
 */
@RestController
@RequestMapping("/api")
public class ChatController {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public ChatController(MessageRepository messageRepository, UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/users/search") // <-- NEW ENDPOINT
    public ResponseEntity<List<String>> searchUsers(@RequestParam("query") String query) {
        // Query the repository for users matching the partial query
        List<User> users = userRepository.findByUsernameContainingIgnoreCase(query);

        // Map User entities to a list of usernames
        List<String> usernames = users.stream()
                .map(User::getUsername)
                .collect(Collectors.toList());

        return ResponseEntity.ok(usernames);
    }

    @GetMapping("/chats/partners") // <-- NEW ENDPOINT
    public ResponseEntity<Set<String>> getChatPartners(@RequestParam("username") String username) {
        List<String> partnersList = messageRepository.findUniqueChatPartners(username);
        
        // Use a Set to ensure uniqueness and filter out the user's own username
        Set<String> partners = partnersList.stream()
            .filter(partner -> !partner.equals(username))
            .collect(Collectors.toSet());
        
        return ResponseEntity.ok(partners);
    }

    /**
     * GET /api/messages?sender={username1}&receiver={username2}
     * Loads the entire chat history between two specified usernames.
     */
    @GetMapping("/messages")
    public ResponseEntity<List<MessagePayload>> getChatHistory(
            @RequestParam("sender") String user1,
            @RequestParam("receiver") String user2) {

        List<ChatMessage> history = messageRepository.findChatHistory(user1, user2);

        // Convert JPA entities to the DTO payload for consistent response structure
        List<MessagePayload> payloads = history.stream()
                .map(MessagePayload::fromChatMessage)
                .collect(Collectors.toList());

        return ResponseEntity.ok(payloads);
    }
}

