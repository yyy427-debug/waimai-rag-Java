package com.example.dto;

import lombok.Data;

/**
 * 商家查询请求参数
 */
@Data
public class StoreQueryDTO {
    private String address; // 用户地址（用于推荐附近商家）
    private Integer pageSize = 10; // 每页数量，默认10
    private Integer pageNum = 1; // 页码，默认1
}