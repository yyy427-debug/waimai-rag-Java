package com.example.dto;

import lombok.Data;

/**
 * 商品查询DTO（分页+按商家筛选）
 */
@Data
public class GoodsQueryDTO {
    // 页码
    private Integer pageNum = 1;

    // 每页条数
    private Integer pageSize = 10;

    // 关联商家的store_id（必传）
    private String storeId;
}