package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体类（对应数据库表：t_store_goods）
 */
@Data
@TableName("t_store_goods")
public class Goods {
    // 数据库t_store_goods的主键（自增）
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 商品唯一标识（对应t_store_goods.goods_id）
    private String goodsId;

    // 关联商家的store_id（对应t_store_goods.store_id）
    private String storeId;

    // 商品名称（对应t_store_goods.name）
    private String name;

    // 商品主图（对应t_store_goods.main_pic）
    @TableField("main_pic")
    private String mainPic;

    // 商品价格（对应t_store_goods.price）
    private BigDecimal price;

    // 商品原价（对应t_store_goods.old_price）
    @TableField("old_price")
    private BigDecimal oldPrice;

    // 商品标签（对应t_store_goods.tag）
    private String tag;

    // 商品销量（对应t_store_goods.sales）
    private Integer sales;

    // 商品状态（对应t_store_goods.status）
    private Integer status;

    // 创建时间（对应t_store_goods.create_time）
    @TableField("create_time")
    private LocalDateTime createTime;

    // 更新时间（对应t_store_goods.update_time）
    @TableField("update_time")
    private LocalDateTime updateTime;
}