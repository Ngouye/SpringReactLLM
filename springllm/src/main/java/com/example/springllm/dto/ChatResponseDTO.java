package com.example.springllm.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ChatResponseDTO {
    private Long id;
    private String content;
    private String sender;
    private LocalDateTime createdAt;
}