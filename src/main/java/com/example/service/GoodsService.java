package com.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.dto.GoodsDTO;
import com.example.dto.GoodsQueryDTO;
import com.example.entity.Goods;

/**
 * 商品Service
 */
public interface GoodsService extends IService<Goods> {
    // 根据商家store_id查询商品列表（分页）
    IPage<GoodsDTO> getGoodsByStoreId(GoodsQueryDTO queryDTO);
}