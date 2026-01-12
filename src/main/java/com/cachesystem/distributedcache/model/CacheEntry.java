package com.cachesystem.distributedcache.model;

import lombok.Data;

@Data
public class CacheEntry {
    private String key;
    private String value;
    private long accessCount;
    private long lastAccessTime;
    private long expiryTime;
    private long creationTime;
    
    public CacheEntry(String key, String value, long ttlSeconds) {
        this.key = key;
        this.value = value;
        this.accessCount = 0;
        this.lastAccessTime = System.currentTimeMillis();
        this.creationTime = System.currentTimeMillis();
        this.expiryTime = ttlSeconds > 0 ? 
            System.currentTimeMillis() + (ttlSeconds * 1000) : Long.MAX_VALUE;
    }
    
    public void access() {
        this.accessCount++;
        this.lastAccessTime = System.currentTimeMillis();
    }
    
    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}
