package com.hospigo.aivoice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.hospigo")
public class AiVoiceServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiVoiceServiceApplication.class, args);
    }
}
