package com.example.promptlab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PromptLabApplication {
    public static void main(String[] args) {
        SpringApplication.run(PromptLabApplication.class, args);
    }
}
