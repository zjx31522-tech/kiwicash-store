package com.kiwicash;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class KiwicashApplication {

    public static void main(String[] args) {
        SpringApplication.run(KiwicashApplication.class, args);
        System.out.println("🚀 KIWICASH iniciado correctamente");
    }
}