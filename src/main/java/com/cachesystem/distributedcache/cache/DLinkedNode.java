package com.cachesystem.distributedcache.cache;

import com.cachesystem.distributedcache.model.CacheEntry;

public class DLinkedNode {
    public String key;
    public CacheEntry value;
    public DLinkedNode prev;
    public DLinkedNode next;
    
    public DLinkedNode() {}
    
    public DLinkedNode(String key, CacheEntry value) {
        this.key = key;
        this.value = value;
    }
}
