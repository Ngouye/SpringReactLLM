package com.example.springllm.service;

import com.example.springllm.dto.ChatResponseDTO;
import com.example.springllm.entity.ChatMessage;
import com.example.springllm.entity.User;
import com.example.springllm.repository.ChatMessageRepository;
import com.example.springllm.repository.UserRepository;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatModel chatModel;
    private final ChatMessageRepository messageRepository;
    private final UserRepository userRepository; // AJOUT : Pour récupérer l'utilisateur connecté

    public ChatService(ChatModel chatModel, ChatMessageRepository messageRepository, UserRepository userRepository) {
        this.chatModel = chatModel;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    /**
     * Méthode synchrone : Génère la réponse globale et lie les messages au compte utilisateur.
     */
    public ChatMessage generateAndSaveResponse(String userMessageContent, String username) {
        // Récupérer l'utilisateur connecté depuis la base de données
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + username));

        // 1. Sauvegarder le message de l'utilisateur rattaché à son compte
        ChatMessage userMessage = new ChatMessage();
        userMessage.setContent(userMessageContent);
        userMessage.setSender("USER");
        userMessage.setCreatedAt(LocalDateTime.now());
        userMessage.setUser(currentUser); // LIEN CRUCIAL
        messageRepository.save(userMessage);

        // 2. Appeler le LLM de manière synchrone via ChatModel
        String aiResponse = chatModel.call(userMessageContent);

        // 3. Sauvegarder la réponse complète de l'IA (BOT) rattachée au même compte
        ChatMessage aiMessage = new ChatMessage();
        aiMessage.setContent(aiResponse);
        aiMessage.setSender("BOT");
        aiMessage.setCreatedAt(LocalDateTime.now());
        aiMessage.setUser(currentUser); // LIEN CRUCIAL

        return messageRepository.save(aiMessage);
    }

    /**
     * Méthode de streaming (Server-Sent Events) cloisonnée par utilisateur.
     */
    public Flux<String> streamChatAndSave(String userMessageContent, String username) {
        // Récupérer l'utilisateur connecté
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + username));

        // 1. Sauvegarder le message de l'utilisateur
        ChatMessage userMessage = new ChatMessage();
        userMessage.setContent(userMessageContent);
        userMessage.setSender("USER");
        userMessage.setCreatedAt(LocalDateTime.now());
        userMessage.setUser(currentUser); // LIEN CRUCIAL
        messageRepository.save(userMessage);

        // StringBuilder pour reconstituer la réponse complète de l'IA reçue par morceaux
        StringBuilder aiResponseBuilder = new StringBuilder();

        // 2. Appeler le LLM en mode Streaming (Flux réactif)
        return chatModel.stream(userMessageContent)
                .doOnNext(aiResponseBuilder::append)
                .doOnComplete(() -> {
                    // Une fois que le flux est terminé, on sauvegarde la réponse globale en BDD
                    ChatMessage aiMessage = new ChatMessage();
                    aiMessage.setContent(aiResponseBuilder.toString());
                    aiMessage.setSender("BOT");
                    aiMessage.setCreatedAt(LocalDateTime.now());
                    aiMessage.setUser(currentUser); // LIEN CRUCIAL
                    messageRepository.save(aiMessage);
                });
    }

    /**
     * CORRECTION : Récupération de l'historique ordonné UNIQUEMENT pour l'utilisateur spécifié.
     */
    public List<ChatResponseDTO> getChatHistoryByUsername(String username) {
        // Récupérer l'utilisateur connecté
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + username));

        // Utilisation de la méthode personnalisée du repository pour filtrer par utilisateur
        return messageRepository.findByUserOrderByCreatedAtAsc(currentUser).stream()
                .map(msg -> new ChatResponseDTO(msg.getId(), msg.getContent(), msg.getSender(), msg.getCreatedAt()))
                .collect(Collectors.toList());
    }
}