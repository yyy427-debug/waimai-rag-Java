package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.dto.StoreDTO;
import com.example.dto.StoreQueryDTO;
import com.example.entity.Store;

/**
 * 商家Service（必须继承MyBatis-Plus的IService，才能使用save/updateById等方法）
 */
public interface StoreService extends IService<Store> { // 关键：继承IService<Store>
    // 原有查询方法
    IPage<StoreDTO> getRecommendStores(StoreQueryDTO queryDTO);
}