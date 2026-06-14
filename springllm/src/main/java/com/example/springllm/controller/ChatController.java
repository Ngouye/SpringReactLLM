package com.example.springllm.controller;

import com.example.springllm.dto.ChatRequest;
import com.example.springllm.dto.ChatResponseDTO;
import com.example.springllm.entity.ChatMessage;
import com.example.springllm.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:5173")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * Méthode utilitaire privée pour extraire le nom de l'utilisateur
     * actuellement authentifié par le TokenFilter.
     */
    private String getAuthenticatedUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    /**
     * Endpoint synchrone : Génère la réponse de l'IA et l'associe
     * uniquement à l'utilisateur connecté.
     */
    @PostMapping
    public ResponseEntity<ChatMessage> handleChat(@RequestBody ChatRequest request) {
        String username = getAuthenticatedUsername();

        // CORRECTION : On passe le username au service pour lier le message en base
        ChatMessage savedMessage = chatService.generateAndSaveResponse(request.getMessage(), username);
        return ResponseEntity.ok(savedMessage);
    }

    /**
     * Endpoint réactif (Streaming / SSE) lié à l'utilisateur connecté.
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@RequestBody ChatRequest request) {
        String username = getAuthenticatedUsername();

        // CORRECTION : On adapte le flux pour prendre en compte l'utilisateur
        return chatService.streamChatAndSave(request.getMessage(), username);
    }

    /**
     * Endpoint pour récupérer l'historique STRICT de l'utilisateur connecté
     */
    @GetMapping("/history")
    public ResponseEntity<List<ChatResponseDTO>> getHistory() {
        String username = getAuthenticatedUsername();

        // CORRECTION : On ne récupère plus TOUTE la table, mais uniquement l'historique du user
        List<ChatResponseDTO> userHistory = chatService.getChatHistoryByUsername(username);
        return ResponseEntity.ok(userHistory);
    }
}