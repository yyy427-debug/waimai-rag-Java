package com.example.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.dto.StoreDTO;
import com.example.dto.StoreQueryDTO;
import com.example.entity.Store;
import com.example.entity.Goods;
import com.example.service.StoreService;
import com.example.service.GoodsService;
import com.example.util.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/store")
public class StoreController {
    private static final Logger log = LoggerFactory.getLogger(StoreController.class);

    // 图片保存的根路径
    @Value("${file.upload.path:C:\\Users\\26606\\Documents\\rag-recommend1\\waimai-rag\\static\\food}")
    private String uploadPath;

    // 图片访问的基础URL
    @Value("${file.access.url:/static/food/}")
    private String accessUrl;

    @Resource
    private StoreService storeService;
    @Resource
    private GoodsService goodsService; // 修正变量名小写

    // ========== 原有接口（完全不变） ==========
    @PostMapping("/recommend")
    public Result<Page<Store>> getRecommendStores(@RequestBody StoreQueryDTO queryDTO) {
        try {
            Page<Store> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
            Page<Store> storePage = storeService.page(page);
            return Result.success(storePage);
        } catch (Exception e) {
            log.error("查询商家列表失败", e);
            return Result.fail("查询商家列表失败：" + e.getMessage());
        }
    }

    @PostMapping("/add")
    public Result<Boolean> addStore(@RequestBody StoreDTO storeDTO) {
        Store store = new Store();
        BeanUtils.copyProperties(storeDTO, store);
        boolean success = storeService.save(store);
        return Result.success(success);
    }

    @PostMapping("/update")
    public Result<Boolean> updateStore(@RequestBody StoreDTO storeDTO) {
        Store store = new Store();
        BeanUtils.copyProperties(storeDTO, store);
        boolean success = storeService.updateById(store);
        return Result.success(success);
    }

    @PostMapping("/delete/{storeId}")
    public Result<?> deleteStore(@PathVariable("storeId") String storeId) {
        try {
            goodsService.remove(Wrappers.<Goods>lambdaQuery()
                    .eq(Goods::getStoreId, storeId));
            boolean isDeleted = storeService.removeById(storeId);
            if (isDeleted) {
                return Result.success("商家及关联菜品删除成功");
            } else {
                return Result.fail("删除失败：未找到ID为" + storeId + "的商家");
            }
        } catch (Exception e) {
            log.error("删除商家异常", e);
            return Result.fail("删除失败：" + e.getMessage());
        }
    }

    // ========== 新增：图片上传接口（去掉StoreVO，用Map返回） ==========
    @PostMapping("/upload")
    public Result<?> uploadStoreImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("storeName") String storeName) {
        // 1. 校验参数
        if (file.isEmpty()) {
            return Result.fail("上传失败：图片文件不能为空");
        }
        if (storeName == null || storeName.trim().isEmpty()) {
            return Result.fail("上传失败：商家名称不能为空");
        }

        // 2. 校验文件类型（仅允许jpg/png/jpeg/webp）
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            return Result.fail("上传失败：文件格式无效");
        }
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        if (!suffix.matches("\\.(jpg|png|jpeg|webp)$")) {
            return Result.fail("上传失败：仅支持jpg/png/jpeg/webp格式图片");
        }

        try {
            // 3. 创建保存目录（不存在则自动创建）
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                boolean mkdirs = uploadDir.mkdirs();
                if (!mkdirs) {
                    return Result.fail("上传失败：无法创建图片保存目录");
                }
                log.info("图片保存目录已创建：{}", uploadPath);
            }

            // 4. 生成唯一文件名（UUID+后缀，避免重复）
            String uniqueFileName = UUID.randomUUID().toString() + suffix;
            File targetFile = new File(uploadDir, uniqueFileName);

            // 5. 保存图片到指定路径
            FileCopyUtils.copy(file.getInputStream(), new java.io.FileOutputStream(targetFile));
            log.info("图片已保存到：{}", targetFile.getAbsolutePath());

            // 6. 生成图片访问URL（前端可访问的路径）
            String imageUrl = accessUrl + uniqueFileName;

            // 7. 保存商家名称+图片URL到MySQL
            Store store = storeService.getOne(Wrappers.<Store>lambdaQuery()
                    .eq(Store::getName, storeName.trim()));
            if (store == null) {
                // 新增商家
                store = new Store();
                store.setName(storeName.trim());
                store.setAvatar(imageUrl); // 保存图片URL到avatar字段
                storeService.save(store);
                log.info("新增商家：{}，图片URL：{}", storeName, imageUrl);
            } else {
                // 更新现有商家的图片URL
                store.setAvatar(imageUrl);
                storeService.updateById(store);
                log.info("更新商家{}的图片URL：{}", storeName, imageUrl);
            }

            // 8. 用Map封装返回数据（替代StoreVO，无需新增类）
            Map<String, String> resultMap = new HashMap<>();
            resultMap.put("storeName", storeName.trim());
            resultMap.put("imageUrl", imageUrl);
            resultMap.put("filePath", targetFile.getAbsolutePath());

            // 匹配Result工具类的success(T data, String message)方法（数据在前、消息在后）
            return Result.success(resultMap, "上传成功");

        } catch (IOException e) {
            log.error("图片上传/保存失败", e);
            return Result.fail("上传失败：" + e.getMessage());
        }
    }
    /**
     * 新增：根据商家名称查询商家（含头像URL）
     */
    @PostMapping("/getByName")
    public Result<Store> getStoreByName(@RequestParam("name") String name) {
        try {
            // 精确匹配商家名称
            Store store = storeService.getOne(Wrappers.<Store>lambdaQuery()
                    .eq(Store::getName, name.trim()));
            if (store != null) {
                return Result.success(store); // 返回包含avatar（头像URL）的商家对象
            } else {
                return Result.fail("未找到名称为【" + name + "】的商家");
            }
        } catch (Exception e) {
            log.error("根据名称查询商家失败", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }
}