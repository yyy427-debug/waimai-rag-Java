package com.example.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 商品DTO（前端交互用）
 */
@Data
public class GoodsDTO {
    // 主键（编辑时需要）
    private Integer id;

    // 商品唯一标识
    private String goodsId;

    // 关联商家的store_id
    private String storeId;

    // 商品名称
    private String name;

    // 商品主图
    private String mainPic;

    // 商品价格
    private BigDecimal price;

    // 商品原价
    private BigDecimal oldPrice;

    // 商品标签
    private String tag;

    // 商品销量
    private Integer sales;

    // 商品状态
    private Integer status;
}