package com.cachesystem.distributedcache.cache;

import com.cachesystem.distributedcache.model.CacheEntry;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class LFUCache {
    private final int capacity;
    private final Map<String, CacheEntry> cache;
    private final Map<String, Long> frequencyMap;
    private final Map<Long, LinkedHashSet<String>> frequencyList;
    private long minFrequency;
    private final ReentrantReadWriteLock lock;
    private long evictionCount = 0;
    
    public LFUCache(int capacity) {
        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.frequencyMap = new HashMap<>();
        this.frequencyList = new HashMap<>();
        this.minFrequency = 0;
        this.lock = new ReentrantReadWriteLock();
    }
    
    public CacheEntry get(String key) {
        lock.readLock().lock();
        try {
            if (!cache.containsKey(key)) {
                return null;
            }
            
            CacheEntry entry = cache.get(key);
            
            // Check if expired
            if (entry.isExpired()) {
                lock.readLock().unlock();
                lock.writeLock().lock();
                try {
                    removeFromFrequencyList(key);
                    cache.remove(key);
                    frequencyMap.remove(key);
                    return null;
                } finally {
                    lock.readLock().lock();
                    lock.writeLock().unlock();
                }
            }
            
            // Update frequency
            lock.readLock().unlock();
            lock.writeLock().lock();
            try {
                updateFrequency(key);
                entry.access();
                return entry;
            } finally {
                lock.readLock().lock();
                lock.writeLock().unlock();
            }
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public void put(String key, CacheEntry entry) {
        lock.writeLock().lock();
        try {
            if (capacity <= 0) {
                return;
            }
            
            if (cache.containsKey(key)) {
                // Update existing
                cache.put(key, entry);
                updateFrequency(key);
            } else {
                // Add new
                if (cache.size() >= capacity) {
                    // Evict LFU
                    evictLFU();
                }
                
                cache.put(key, entry);
                frequencyMap.put(key, 1L);
                frequencyList.computeIfAbsent(1L, k -> new LinkedHashSet<>()).add(key);
                minFrequency = 1;
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    public boolean delete(String key) {
        lock.writeLock().lock();
        try {
            if (cache.containsKey(key)) {
                removeFromFrequencyList(key);
                cache.remove(key);
                frequencyMap.remove(key);
                return true;
            }
            return false;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    private void updateFrequency(String key) {
        long freq = frequencyMap.get(key);
        frequencyMap.put(key, freq + 1);
        
        // Remove from current frequency list
        frequencyList.get(freq).remove(key);
        if (frequencyList.get(freq).isEmpty()) {
            frequencyList.remove(freq);
            if (minFrequency == freq) {
                minFrequency++;
            }
        }
        
        // Add to new frequency list
        frequencyList.computeIfAbsent(freq + 1, k -> new LinkedHashSet<>()).add(key);
    }
    
    private void removeFromFrequencyList(String key) {
        if (frequencyMap.containsKey(key)) {
            long freq = frequencyMap.get(key);
            frequencyList.get(freq).remove(key);
            if (frequencyList.get(freq).isEmpty()) {
                frequencyList.remove(freq);
            }
        }
    }
    
    private void evictLFU() {
        if (frequencyList.containsKey(minFrequency)) {
            LinkedHashSet<String> keys = frequencyList.get(minFrequency);
            String keyToEvict = keys.iterator().next();
            keys.remove(keyToEvict);
            if (keys.isEmpty()) {
                frequencyList.remove(minFrequency);
            }
            cache.remove(keyToEvict);
            frequencyMap.remove(keyToEvict);
            evictionCount++;
        }
    }
    
    public int size() {
        lock.readLock().lock();
        try {
            return cache.size();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public long getEvictionCount() {
        lock.readLock().lock();
        try {
            return evictionCount;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public void clear() {
        lock.writeLock().lock();
        try {
            cache.clear();
            frequencyMap.clear();
            frequencyList.clear();
            minFrequency = 0;
        } finally {
            lock.writeLock().unlock();
        }
    }
}
