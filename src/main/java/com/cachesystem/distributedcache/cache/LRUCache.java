package com.cachesystem.distributedcache.cache;

import com.cachesystem.distributedcache.model.CacheEntry;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class LRUCache {
    private final int capacity;
    private final Map<String, DLinkedNode> cache;
    private final DLinkedNode head;
    private final DLinkedNode tail;
    private final ReentrantReadWriteLock lock;
    private long evictionCount = 0;
    
    public LRUCache(int capacity) {
        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.head = new DLinkedNode();
        this.tail = new DLinkedNode();
        this.lock = new ReentrantReadWriteLock();
        head.next = tail;
        tail.prev = head;
    }
    
    public CacheEntry get(String key) {
        lock.readLock().lock();
        try {
            DLinkedNode node = cache.get(key);
            if (node == null) {
                return null;
            }
            
            // Check if expired
            if (node.value.isExpired()) {
                lock.readLock().unlock();
                lock.writeLock().lock();
                try {
                    removeNode(node);
                    cache.remove(key);
                    return null;
                } finally {
                    lock.readLock().lock();
                    lock.writeLock().unlock();
                }
            }
            
            // Move to head (most recently used)
            lock.readLock().unlock();
            lock.writeLock().lock();
            try {
                moveToHead(node);
                node.value.access();
                return node.value;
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
            DLinkedNode node = cache.get(key);
            
            if (node != null) {
                // Update existing
                node.value = entry;
                moveToHead(node);
            } else {
                // Add new
                DLinkedNode newNode = new DLinkedNode(key, entry);
                cache.put(key, newNode);
                addToHead(newNode);
                
                if (cache.size() > capacity) {
                    // Evict LRU
                    DLinkedNode lru = removeTail();
                    cache.remove(lru.key);
                    evictionCount++;
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    public boolean delete(String key) {
        lock.writeLock().lock();
        try {
            DLinkedNode node = cache.get(key);
            if (node != null) {
                removeNode(node);
                cache.remove(key);
                return true;
            }
            return false;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    private void addToHead(DLinkedNode node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
    }
    
    private void removeNode(DLinkedNode node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }
    
    private void moveToHead(DLinkedNode node) {
        removeNode(node);
        addToHead(node);
    }
    
    private DLinkedNode removeTail() {
        DLinkedNode node = tail.prev;
        removeNode(node);
        return node;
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
            head.next = tail;
            tail.prev = head;
        } finally {
            lock.writeLock().unlock();
        }
    }
}
