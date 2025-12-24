package com.example.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.dto.GoodsDTO;
import com.example.dto.GoodsQueryDTO;
import com.example.entity.Goods;
import com.example.entity.Store; // 1. 新增：导入Store实体类
import com.example.service.GoodsService;
import com.example.service.StoreService; // 2. 新增：导入StoreService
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
import java.util.regex.Pattern;

/**
 * 商品控制器（支持图片上传+完整CRUD，适配String类型storeId）
 */
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    // 日志实例
    private static final Logger log = LoggerFactory.getLogger(GoodsController.class);
    // 数字格式正则（校验storeId是否为数字字符串）
    private static final Pattern NUM_PATTERN = Pattern.compile("^\\d+$");

    // ========== 图片上传配置（复用商家的路径配置） ==========
    @Value("${file.upload.path:C:\\Users\\26606\\Documents\\rag-recommend1\\waimai-rag\\static\\food}")
    private String uploadPath;

    @Value("${file.access.url:/static/food/}")
    private String accessUrl;

    @Resource
    private GoodsService goodsService;
    @Resource
    private StoreService storeService; // 3. 新增：注入StoreService


    /**
     * 菜品图片上传接口（适配String类型storeId）
     * 前端请求：POST /api/goods/upload
     * 参数：file(图片文件)、goodsName(菜品名称)、storeId(所属商家ID，字符串类型)
     */
    @PostMapping("/upload")
    public Result<?> uploadGoodsImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("goodsName") String goodsName,
            @RequestParam("storeId") String storeId) {
        // 1. 基础参数校验
        if (file.isEmpty()) {
            return Result.fail("上传失败：图片文件不能为空");
        }
        if (goodsName == null || goodsName.trim().isEmpty()) {
            return Result.fail("上传失败：菜品名称不能为空");
        }
        // 校验storeId：非空 + 数字格式（符合数据库存储规范）
        if (storeId == null || storeId.trim().isEmpty()) {
            return Result.fail("上传失败：所属商家ID不能为空");
        }
        if (!NUM_PATTERN.matcher(storeId.trim()).matches()) {
            return Result.fail("上传失败：商家ID必须是数字格式");
        }

        // 2. 文件类型校验（仅允许jpg/png/jpeg/webp）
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
                log.info("菜品图片保存目录已创建：{}", uploadPath);
            }

            // 4. 生成唯一文件名（UUID+后缀，避免重复）
            String uniqueFileName = UUID.randomUUID().toString() + suffix;
            File targetFile = new File(uploadDir, uniqueFileName);

            // 5. 保存图片到指定路径
            FileCopyUtils.copy(file.getInputStream(), new java.io.FileOutputStream(targetFile));
            log.info("菜品图片已保存到：{}", targetFile.getAbsolutePath());

            // 6. 生成图片访问URL（前端可访问的路径）
            String imageUrl = accessUrl + uniqueFileName;

            // 7. 保存/更新菜品的图片URL（使用String类型storeId）
            Goods goods = goodsService.getOne(Wrappers.<Goods>lambdaQuery()
                    .eq(Goods::getName, goodsName.trim())
                    .eq(Goods::getStoreId, storeId.trim())); // 匹配实体类String类型
            if (goods == null) {
                // 新增菜品（初始化String类型storeId）
                goods = new Goods();
                goods.setName(goodsName.trim());
                goods.setStoreId(storeId.trim()); // 直接赋值String类型
                goods.setMainPic(imageUrl);
                goodsService.save(goods);
                log.info("新增菜品：{}（商家ID：{}），图片URL：{}", goodsName, storeId, imageUrl);
            } else {
                // 更新现有菜品的图片URL
                goods.setMainPic(imageUrl);
                goodsService.updateById(goods);
                log.info("更新菜品{}（商家ID：{}）的图片URL：{}", goodsName, storeId, imageUrl);
            }

            // 8. 返回图片相关信息（纯String类型，无类型转换）
            Map<String, String> resultMap = new HashMap<>();
            resultMap.put("goodsName", goodsName.trim());
            resultMap.put("storeId", storeId.trim());
            resultMap.put("imageUrl", imageUrl);
            resultMap.put("filePath", targetFile.getAbsolutePath());

            return Result.success(resultMap, "菜品图片上传成功");

        } catch (IOException e) {
            log.error("菜品图片上传/保存失败", e);
            return Result.fail("上传失败：" + e.getMessage());
        }
    }

    /**
     * 新增菜品（适配String类型storeId）
     * 前端请求：POST /api/goods/add
     * 参数：GoodsDTO（包含name、price、storeId(String)、mainPic等）
     */
    @PostMapping("/add")
    public Result<Boolean> addGoods(@RequestBody GoodsDTO goodsDTO) {
        try {
            // 基础校验
            if (goodsDTO.getStoreId() == null || goodsDTO.getStoreId().trim().isEmpty()) {
                return Result.fail("新增失败：所属商家ID不能为空");
            }
            if (!NUM_PATTERN.matcher(goodsDTO.getStoreId().trim()).matches()) {
                return Result.fail("新增失败：商家ID必须是数字格式");
            }

            Goods goods = new Goods();
            BeanUtils.copyProperties(goodsDTO, goods);
            // 确保storeId是trim后的字符串
            goods.setStoreId(goodsDTO.getStoreId().trim());
            boolean success = goodsService.save(goods);
            log.info("新增菜品：{}（商家ID：{}），结果：{}", goodsDTO.getName(), goodsDTO.getStoreId(), success);
            return Result.success(success);
        } catch (Exception e) {
            log.error("新增菜品失败", e);
            return Result.fail("新增菜品失败：" + e.getMessage());
        }
    }

    /**
     * 编辑菜品（适配String类型storeId）
     * 前端请求：POST /api/goods/update
     * 参数：GoodsDTO（包含id、name、price、storeId(String)、mainPic等）
     */
    @PostMapping("/update")
    public Result<Boolean> updateGoods(@RequestBody GoodsDTO goodsDTO) {
        try {
            // 校验ID
            if (goodsDTO.getId() == null || goodsDTO.getId() <= 0) {
                return Result.fail("修改失败：菜品ID无效");
            }
            // 校验storeId
            if (goodsDTO.getStoreId() == null || goodsDTO.getStoreId().trim().isEmpty()) {
                return Result.fail("修改失败：所属商家ID不能为空");
            }
            if (!NUM_PATTERN.matcher(goodsDTO.getStoreId().trim()).matches()) {
                return Result.fail("修改失败：商家ID必须是数字格式");
            }

            Goods goods = new Goods();
            BeanUtils.copyProperties(goodsDTO, goods);
            goods.setStoreId(goodsDTO.getStoreId().trim()); // 确保String类型
            boolean success = goodsService.updateById(goods);
            log.info("修改菜品ID：{}（商家ID：{}），结果：{}", goodsDTO.getId(), goodsDTO.getStoreId(), success);
            return Result.success(success);
        } catch (Exception e) {
            log.error("修改菜品失败", e);
            return Result.fail("修改菜品失败：" + e.getMessage());
        }
    }

    /**
     * 删除菜品
     * 前端请求：POST /api/goods/delete/{id}
     */
    @PostMapping("/delete/{id}")
    public Result<Boolean> deleteGoods(@PathVariable Integer id) {
        try {
            boolean success = goodsService.removeById(id);
            log.info("删除菜品ID：{}，结果：{}", id, success);
            return Result.success(success);
        } catch (Exception e) {
            log.error("删除菜品失败", e);
            return Result.fail("删除菜品失败：" + e.getMessage());
        }
    }

    /**
     * 根据商家ID查询菜品列表（带分页，适配String类型storeId）
     * 前端请求：POST /api/goods/listByStore
     * 参数：GoodsQueryDTO（包含storeId(String)、pageNum、pageSize）
     */
    @PostMapping("/listByStore")
    public Result<IPage<GoodsDTO>> getGoodsByStoreId(@RequestBody GoodsQueryDTO queryDTO) {
        try {
            // 校验商家ID（String类型）
            if (queryDTO.getStoreId() == null || queryDTO.getStoreId().trim().isEmpty()) {
                return Result.fail("查询失败：商家ID不能为空");
            }
            if (!NUM_PATTERN.matcher(queryDTO.getStoreId().trim()).matches()) {
                return Result.fail("查询失败：商家ID必须是数字格式");
            }

            // 校验分页参数
            if (queryDTO.getPageNum() == null || queryDTO.getPageNum() <= 0) {
                queryDTO.setPageNum(1); // 默认第一页
            }
            if (queryDTO.getPageSize() == null || queryDTO.getPageSize() <= 0) {
                queryDTO.setPageSize(10); // 默认每页10条
            }

            // 打印请求参数（纯String类型，无类型转换）
            log.info("【商品查询】接收的商家ID：{}，页码：{}，页大小：{}",
                    queryDTO.getStoreId().trim(), queryDTO.getPageNum(), queryDTO.getPageSize());

            // 执行查询（使用String类型storeId）
            IPage<GoodsDTO> goodsPage = goodsService.getGoodsByStoreId(queryDTO);
            // 新增：打印第一条菜品的mainPic路径
            if (goodsPage.getRecords() != null && !goodsPage.getRecords().isEmpty()) {
                log.info("【商品查询】第一条菜品的图片路径：{}", goodsPage.getRecords().get(0).getMainPic());
            }

            // 打印查询结果
            log.info("【商品查询】商家ID={}的查询结果：总数量={}，当前页数据量={}",
                    queryDTO.getStoreId().trim(), goodsPage.getTotal(), goodsPage.getRecords().size());

            return Result.success(goodsPage);
        } catch (Exception e) {
            log.error("查询菜品列表失败", e);
            return Result.fail("查询菜品列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据菜品ID查询单个菜品详情（前端编辑时用）
     * 前端请求：POST /api/goods/getById/{id}
     */
    @PostMapping("/getById/{id}")
    public Result<GoodsDTO> getGoodsById(@PathVariable Integer id) {
        try {
            Goods goods = goodsService.getById(id);
            if (goods == null) {
                return Result.fail("查询失败：未找到ID为" + id + "的菜品");
            }
            GoodsDTO goodsDTO = new GoodsDTO();
            BeanUtils.copyProperties(goods, goodsDTO);
            // 确保返回的storeId是String类型
            goodsDTO.setStoreId(goods.getStoreId());
            return Result.success(goodsDTO);
        } catch (Exception e) {
            log.error("查询菜品详情失败", e);
            return Result.fail("查询菜品详情失败：" + e.getMessage());
        }
    }
}