package com.example.dto;

import lombok.Data;


@Data
public class ChatRequestDTO {

    private String message;         // 与Python的message一致

    private String userAction;     // 与Python的userAction一致

    private Long timestamp;         // 与Python的timestamp一致（Long兼容int）

    private String sessionId;      // 与Python的sessionId一致
}