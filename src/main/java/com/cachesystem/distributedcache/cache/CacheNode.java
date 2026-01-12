package com.cachesystem.distributedcache.cache;

import com.cachesystem.distributedcache.model.CacheEntry;
import lombok.Getter;

@Getter
public class CacheNode {
    private final String nodeName;
    private final LRUCache lruCache;
    private final LFUCache lfuCache;
    private final String evictionPolicy;
    private final int capacity;
    
    public CacheNode(String nodeName, int capacity, String evictionPolicy) {
        this.nodeName = nodeName;
        this.capacity = capacity;
        this.evictionPolicy = evictionPolicy;
        this.lruCache = new LRUCache(capacity);
        this.lfuCache = new LFUCache(capacity);
    }
    
    public CacheEntry get(String key) {
        if ("LFU".equalsIgnoreCase(evictionPolicy)) {
            return lfuCache.get(key);
        } else {
            return lruCache.get(key);
        }
    }
    
    public void put(String key, CacheEntry entry) {
        if ("LFU".equalsIgnoreCase(evictionPolicy)) {
            lfuCache.put(key, entry);
        } else {
            lruCache.put(key, entry);
        }
    }
    
    public boolean delete(String key) {
        if ("LFU".equalsIgnoreCase(evictionPolicy)) {
            return lfuCache.delete(key);
        } else {
            return lruCache.delete(key);
        }
    }
    
    public int getSize() {
        if ("LFU".equalsIgnoreCase(evictionPolicy)) {
            return lfuCache.size();
        } else {
            return lruCache.size();
        }
    }
    
    public long getEvictionCount() {
        if ("LFU".equalsIgnoreCase(evictionPolicy)) {
            return lfuCache.getEvictionCount();
        } else {
            return lruCache.getEvictionCount();
        }
    }
    
    public long getMemoryUsage() {
        // Approximate memory usage in bytes
        return getSize() * 1024L; // Assume ~1KB per entry
    }
    
    public void clear() {
        lruCache.clear();
        lfuCache.clear();
    }
}
