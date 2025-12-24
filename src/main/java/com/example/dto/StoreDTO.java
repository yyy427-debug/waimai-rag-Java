package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商家信息响应对象（返回给前端）
 */
@Data
public class StoreDTO {
    private String storeId; // 商家ID
    private String name; // 商家名称
    private String avatar; // 商家logo
    private BigDecimal mark; // 评分
    private Integer monthlySales; // 月销量
    private String distance; // 距离
    private Integer startingPrice; // 起送价
    private Integer shippingDees; // 配送费
    private String deliveryTime; // 配送时间
}