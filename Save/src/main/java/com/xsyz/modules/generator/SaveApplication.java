package com.xsyz.modules.generator;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@EnableTransactionManagement
@EnableScheduling
@SpringBootApplication()
@MapperScan(basePackages = "com.xsyz.modules.generator.dao")
public class SaveApplication {

    public static void main(String[] args) {
        SpringApplication.run(SaveApplication.class, args);
    }

}
