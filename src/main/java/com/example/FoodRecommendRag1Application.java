package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication

public class FoodRecommendRag1Application {

    public static void main(String[] args) {
        SpringApplication.run(FoodRecommendRag1Application.class, args);
    }
    // 直接在这里声明RestTemplate Bean，Spring会自动管理

}
