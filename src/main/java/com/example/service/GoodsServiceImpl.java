package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dto.GoodsDTO;
import com.example.dto.GoodsQueryDTO;
import com.example.entity.Goods;
import com.example.mapper.GoodsMapper;
import com.example.service.GoodsService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    @Resource
    private GoodsMapper goodsMapper;

    @Override
    public IPage<GoodsDTO> getGoodsByStoreId(GoodsQueryDTO queryDTO) {
        // 1. 分页查询商品（按商家store_id筛选）
        IPage<Goods> goodsPage = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        goodsPage = goodsMapper.selectPage(
                goodsPage,
                new QueryWrapper<Goods>().eq("store_id", queryDTO.getStoreId())
        );

        // 2. 实体类转DTO
        List<GoodsDTO> dtoList = goodsPage.getRecords().stream()
                .map(goods -> {
                    GoodsDTO dto = new GoodsDTO();
                    BeanUtils.copyProperties(goods, dto);
                    return dto;
                })
                .collect(Collectors.toList());

        // 3. 封装分页结果
        IPage<GoodsDTO> dtoPage = new Page<>(
                goodsPage.getCurrent(),
                goodsPage.getSize(),
                goodsPage.getTotal()
        );
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }
}