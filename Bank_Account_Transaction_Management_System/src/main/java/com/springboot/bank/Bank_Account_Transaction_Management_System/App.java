package com.springboot.bank.Bank_Account_Transaction_Management_System;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.springboot.bank")
@EnableJpaRepositories(basePackages = "com.springboot.bank.repository")
@EntityScan(basePackages = "com.springboot.bank.model")
public class App {

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
