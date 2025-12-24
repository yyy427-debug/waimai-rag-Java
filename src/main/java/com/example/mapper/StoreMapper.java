package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page; // 正确的包
import com.example.dto.StoreDTO;
import com.example.entity.Store;
import org.apache.ibatis.annotations.Param;

public interface StoreMapper extends BaseMapper<Store> {
    // 方法名、参数类型、@Param注解必须正确
    IPage<StoreDTO> selectRecommendStores(
            Page<StoreDTO> page,
            @Param("address") String address // 必须加@Param("address")
    );
}