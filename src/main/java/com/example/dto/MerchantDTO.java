package com.example.dto;

import lombok.Data;

/**
 * 商家信息DTO：用于封装推荐结果中的商家数据
 */
@Data
public class MerchantDTO {
    private String merchantId;    // 商家ID
    private String name;          // 商家名称
    private String category;      // 品类（如"川菜"）
    private Double rating;        // 评分
    private String description;   // 描述
    private String reason;        // 推荐理由（RAG生成）
}