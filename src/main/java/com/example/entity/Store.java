package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 商家实体类（完全匹配数据库字段类型）
 */
@Data
@TableName("t_store") // 确保和数据库表名一致
public class Store {
    // 数据库主键id是字符串类型（如s_2025001）
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    // 商家名称
    private String name;
    // 商家头像
    private String avatar;
    // 评分（小数）
    private Double mark;
    // 月售数量
    private Integer monthlySales;
    // 配送费
    private Integer shippingDees;
    // 起送价
    private Integer startingPrice;
    // 距离（如800m）- 字符串类型
    private String distance;
    // 配送时间（如20-45分钟）- 字符串类型
    private String deliveryTime;
    // 地址 - 字符串类型
    private String address;
    // 分类（如快餐）- 字符串类型（核心修复点）
    private String category;
    // 状态（如1/0）- 若数据库是数字则保留Integer，若是字符串则改String
    private Integer status;
}