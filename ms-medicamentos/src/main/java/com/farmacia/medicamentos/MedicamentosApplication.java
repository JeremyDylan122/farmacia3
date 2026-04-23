package com.farmacia.medicamentos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MedicamentosApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicamentosApplication.class, args);
    }
}
