package com.example.controller;


import com.example.dto.ChatRequestDTO;
import com.example.dto.ChatResponseDTO;
import com.example.service.AiChatService;
import com.example.util.Result;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 前端唯一调用接口：接收用户输入+操作信息，转发给Python RAG系统
 */
@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    @Resource
    private AiChatService aiChatService;

    @PostMapping("/chat")
    public Result<ChatResponseDTO> chat(@Validated @RequestBody ChatRequestDTO dto) {
        // 直接调用Service，转发请求到Python RAG系统
        ChatResponseDTO ragResult = aiChatService.callRagSystem(dto);
        return Result.success(ragResult);
    }
}