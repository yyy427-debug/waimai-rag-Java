package com.example.dto;

import lombok.Data;

import java.util.List;

/**
 * 调用FastAPI的请求DTO：封装推荐上下文
 */
@Data
public class FastApiRequest {
    private String userId;
    private List<String> userPreferences;  // 用户偏好（如["川菜", "不辣"]）
    private List<String> recentSearches;   // 最近搜索关键词
    private String location;               // 地理位置
}