package com.example.dto;

import lombok.Data;

/**
 * 返回给前端的结果（直接透传Python RAG系统的推荐结果）
 */
@Data
public class ChatResponseDTO {
    private String response; // RAG系统的智能推荐结果（如："推荐附近3家高评分火锅店：XXX、YYY、ZZZ"）
}