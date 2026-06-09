package com.excellent.routinecompanion;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.excellent.routinecompanion.mapper")
public class RoutineCompanionApplication {
    public static void main(String[] args) {
        SpringApplication.run(RoutineCompanionApplication.class, args);
    }
}