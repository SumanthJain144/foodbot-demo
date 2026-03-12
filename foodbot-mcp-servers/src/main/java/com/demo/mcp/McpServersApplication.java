package com.demo.mcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class McpServersApplication {
    public static void main(String[] args) {
        System.out.println("""
                ╔══════════════════════════════════════════════════╗
                ║      FoodBot MCP Servers  (port 8081)            ║
                ║      delivery-server | payment-server            ║
                ║      inventory-server                            ║
                ╚══════════════════════════════════════════════════╝
                """);
        SpringApplication.run(McpServersApplication.class, args);
    }
}
