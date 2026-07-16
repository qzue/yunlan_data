package com.yunlan;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@MapperScan({"com.yunlan.system.mapper", "com.yunlan.analysis.mapper", "com.yunlan.analysis.engine",
        "com.yunlan.data.mapper"})
public class YunlanApplication {

    public static void main(String[] args) {
        SpringApplication.run(YunlanApplication.class, args);
    }
}
