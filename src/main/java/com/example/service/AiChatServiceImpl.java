package com.example.service;


import com.example.dto.ChatRequestDTO;
import com.example.dto.ChatResponseDTO;
import com.example.entity.ChatRecord;
import com.example.mapper.ChatRecordMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import javax.annotation.Resource;

/**
 * 核心：调用Python RAG系统接口，透传参数和结果
 */
@Service
public class AiChatServiceImpl implements AiChatService {

    // 注入HTTP客户端（用于调用Python接口）
    @Resource
    private RestTemplate restTemplate;

    // 注入聊天记录Mapper（可选：存储用户请求和RAG结果，方便追溯）
    @Resource
    private ChatRecordMapper chatRecordMapper;

    // Python RAG系统的接口地址（配置在application.yml，方便修改）
    @Value("${python.rag.api.url}")
    private String pythonRagApiUrl;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatResponseDTO callRagSystem(ChatRequestDTO dto) {
        try {
            // 1. 调用Python RAG系统接口（透传前端所有参数）
            // Python接口需接收相同结构的JSON参数，并返回 {"response": "推荐结果"} 格式
            ChatResponseDTO ragResponse = restTemplate.postForObject(
                    pythonRagApiUrl,  // Python RAG接口地址（如：http://localhost:5000/api/rag/recommend）
                    dto,            // 透传前端参数（用户输入+操作信息）
                    ChatResponseDTO.class // Python返回结果的封装类
            );

            // 2. 可选：存储用户请求和RAG推荐结果到数据库（方便后续分析）
            saveChatRecord(dto, ragResponse.getResponse());

            // 3. 透传RAG结果给前端
            return ragResponse;

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            // 处理Python接口调用失败（如404、500错误）
            ChatResponseDTO errorResponse = new ChatResponseDTO();
            errorResponse.setResponse("智能推荐服务暂时不可用，请稍后再试（错误：" + e.getStatusCode() + "）");
            return errorResponse;
        } catch (Exception e) {
            // 处理其他异常（如网络超时、Python服务未启动）
            ChatResponseDTO errorResponse = new ChatResponseDTO();
            errorResponse.setResponse("推荐服务连接失败，请检查Python RAG系统是否启动");
            return errorResponse;
        }
    }

    /**
     * 可选：存储用户请求和RAG结果到数据库（不需要可删除）
     */
    private void saveChatRecord(ChatRequestDTO dto, String ragResponse) {
        // 存储用户请求记录
        ChatRecord userRecord = new ChatRecord();
        userRecord.setSessionId(dto.getSessionId());
        userRecord.setSender("user");
        userRecord.setContent("输入：" + dto.getMessage() + " | 操作：" + dto.getUserAction());
        userRecord.setTimestamp(dto.getTimestamp());
        chatRecordMapper.insert(userRecord);

        // 存储RAG推荐结果记录
        ChatRecord ragRecord = new ChatRecord();
        ragRecord.setSessionId(dto.getSessionId());
        ragRecord.setSender("assistant");
        ragRecord.setContent(ragResponse);
        ragRecord.setTimestamp(System.currentTimeMillis());
        chatRecordMapper.insert(ragRecord);
    }
}