package com.aiteacher.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@MapperScan("com.aiteacher.server.user.infrastructure.persistence.mapper")
@ConfigurationPropertiesScan
public class AiTeacherServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiTeacherServerApplication.class, args);
    }
}
