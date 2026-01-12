package com.cachesystem.distributedcache.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "data_store")
@Data
public class DataStore {
    
    @Id
    @Column(name = "key_name")
    private String keyName;
    
    @Column(name = "value_data", nullable = false, columnDefinition = "TEXT")
    private String valueData;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
