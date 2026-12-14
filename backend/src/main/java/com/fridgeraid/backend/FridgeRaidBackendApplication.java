package com.fridgeraid.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class FridgeRaidBackendApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));   // 추가: 서버 시간대를 서울로 고정
        SpringApplication.run(FridgeRaidBackendApplication.class, args);
    }

}
