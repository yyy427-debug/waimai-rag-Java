package com.example.service;


import com.example.dto.ChatRequestDTO;
import com.example.dto.ChatResponseDTO;

public interface AiChatService {
    ChatResponseDTO callRagSystem(ChatRequestDTO dto);
}