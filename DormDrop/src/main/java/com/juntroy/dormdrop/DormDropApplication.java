package com.juntroy.dormdrop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.juntroy.dormdrop.mapper")
public class DormDropApplication {

    public static void main(String[] args) {
        SpringApplication.run(DormDropApplication.class, args);
    }

}
