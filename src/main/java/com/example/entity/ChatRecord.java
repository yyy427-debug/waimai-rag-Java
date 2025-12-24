package com.example.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("chat_record")
public class ChatRecord {
    @TableId(type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Long id;
    private String sessionId; // 会话ID
    private String sender;    // user/assistant
    private String content;   // 内容（用户输入+操作 / RAG推荐结果）
    private Long timestamp;   // 时间戳
}