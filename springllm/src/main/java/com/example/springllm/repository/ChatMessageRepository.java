package com.example.springllm.repository;

import com.example.springllm.entity.ChatMessage;
import com.example.springllm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    // Récupère uniquement l'historique de l'utilisateur connecté
    List<ChatMessage> findByUserOrderByCreatedAtAsc(User user);
}