package com.cachesystem.distributedcache.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "cache_stats")
@Data
public class CacheStats {
    
    @Id
    private Integer id = 1;
    
    @Column(name = "total_requests")
    private Long totalRequests = 0L;
    
    @Column(name = "hits")
    private Long hits = 0L;
    
    @Column(name = "misses")
    private Long misses = 0L;
    
    @Column(name = "evictions")
    private Long evictions = 0L;
    
    @Column(name = "avg_response_time")
    private Double avgResponseTime = 0.0;
    
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }
}
