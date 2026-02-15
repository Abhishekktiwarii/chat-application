package com.chatapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Redis Chat Application
 * 
 * @author ChatApp Team
 * @version 1.0.0
 */
@SpringBootApplication
public class RedisChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedisChatApplication.class, args);
    }
}
