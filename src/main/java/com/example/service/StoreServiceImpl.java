package com.example.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dto.StoreDTO;
import com.example.dto.StoreQueryDTO;
import com.example.entity.Store;
import com.example.mapper.StoreMapper;
import com.example.service.StoreService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store> implements StoreService { // 继承ServiceImpl+实现StoreService

    @Resource
    private StoreMapper storeMapper;

    // 原有查询方法
    @Override
    public IPage<StoreDTO> getRecommendStores(StoreQueryDTO queryDTO) {
        IPage<Store> storePage = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        storePage = storeMapper.selectPage(storePage, null);

        List<StoreDTO> dtoList = storePage.getRecords().stream()
                .map(store -> {
                    StoreDTO dto = new StoreDTO();
                    BeanUtils.copyProperties(store, dto);
                    return dto;
                })
                .collect(Collectors.toList());

        IPage<StoreDTO> dtoPage = new Page<>(storePage.getCurrent(), storePage.getSize(), storePage.getTotal());
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }
}