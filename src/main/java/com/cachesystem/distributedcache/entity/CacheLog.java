package com.cachesystem.distributedcache.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "cache_logs")
@Data
public class CacheLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "timestamp")
    private LocalDateTime timestamp;
    
    @Column(name = "key_name", nullable = false)
    private String keyName;
    
    @Column(name = "operation", nullable = false)
    private String operation;
    
    @Column(name = "hit_or_miss")
    private String hitOrMiss;
    
    @Column(name = "response_time_ms")
    private Long responseTimeMs;
    
    @Column(name = "node_name")
    private String nodeName;
    
    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}
