package com.example.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // 允许所有后端接口
                // 1. 明确允许的前端域名（不要用*，后续带Token需要具体域名）
                .allowedOrigins("http://localhost:8081")  // 前端运行地址（比如Vue默认8080，若改了则对应）
                .allowedOrigins("http://localhost:8000")  // 前端运行地址（比如Vue默认8080，若改了则对应）
                .allowedOrigins("http://localhost:5173")  // 前端运行地址（比如Vue默认8080，若改了则对应）
                // 2. 允许的请求方法（包含OPTIONS预检请求）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // 3. 允许的请求头（必须包含Content-Type，前端发JSON需要）
                .allowedHeaders("Content-Type", "Authorization","userId")  // Authorization后续带Token用
                // 4. 允许携带凭证（cookies/Token，前后端一致）
                .allowCredentials(true)
                // 5. 预检请求有效期（避免频繁发OPTIONS）
                .maxAge(3600); // 1小时内不用重复发预检请求
    }
}