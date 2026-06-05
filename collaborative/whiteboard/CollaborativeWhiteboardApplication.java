package com.collaborative.whiteboard;

import com.collaborative.whiteboard.config.AppProperties;
import com.collaborative.whiteboard.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Entry point for the collaborative whiteboard backend.
 * Enables auto-configuration for Web, Security, JPA, Redis, and WebSocket.
 */
@SpringBootApplication
@EnableConfigurationProperties({JwtProperties.class, AppProperties.class})
public class CollaborativeWhiteboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(CollaborativeWhiteboardApplication.class, args);
    }
}
