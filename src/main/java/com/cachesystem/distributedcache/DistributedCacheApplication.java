package com.cachesystem.distributedcache;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DistributedCacheApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(DistributedCacheApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("Distributed Cache System is Running!");
        System.out.println("Access Dashboard: http://localhost:8080");
        System.out.println("========================================\n");
    }
}
