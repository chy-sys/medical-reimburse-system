package com.wzxy.medical_backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.wzxy.medical_backend.mapper")
public class MedicalBackendApplication {

    public static void main(String[] args) {

        SpringApplication.run(MedicalBackendApplication.class, args);
    }

}
