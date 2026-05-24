package com.hospigo.review;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.hospigo")
public class ReviewRatingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReviewRatingServiceApplication.class, args);
    }
}
