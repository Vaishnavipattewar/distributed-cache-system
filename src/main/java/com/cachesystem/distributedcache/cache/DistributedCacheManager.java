package com.cachesystem.distributedcache.cache;

import com.cachesystem.distributedcache.model.CacheEntry;
import lombok.Getter;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class DistributedCacheManager {
    
    @Getter
    private final Map<String, CacheNode> nodes;
    private final int nodeCount = 3;
    
    public DistributedCacheManager() {
        this.nodes = new HashMap<>();
        // Initialize 3 cache nodes with different configurations
        nodes.put("Node_A", new CacheNode("Node_A", 100, "LRU"));
        nodes.put("Node_B", new CacheNode("Node_B", 100, "LRU"));
        nodes.put("Node_C", new CacheNode("Node_C", 100, "LFU"));
    }
    
    /**
     * Hash function to determine which node should handle a key
     * Uses consistent hashing based on key's hashCode
     */
    public String getNodeForKey(String key) {
        int hash = Math.abs(key.hashCode());
        int nodeIndex = hash % nodeCount;
        
        switch (nodeIndex) {
            case 0:
                return "Node_A";
            case 1:
                return "Node_B";
            case 2:
                return "Node_C";
            default:
                return "Node_A";
        }
    }
    
    public CacheNode getNode(String nodeName) {
        return nodes.get(nodeName);
    }
    
    public CacheEntry get(String key) {
        String nodeName = getNodeForKey(key);
        CacheNode node = nodes.get(nodeName);
        return node.get(key);
    }
    
    public void put(String key, CacheEntry entry) {
        String nodeName = getNodeForKey(key);
        CacheNode node = nodes.get(nodeName);
        node.put(key, entry);
    }
    
    public boolean delete(String key) {
        String nodeName = getNodeForKey(key);
        CacheNode node = nodes.get(nodeName);
        return node.delete(key);
    }
    
    public long getTotalEvictions() {
        return nodes.values().stream()
                .mapToLong(CacheNode::getEvictionCount)
                .sum();
    }
    
    public int getTotalSize() {
        return nodes.values().stream()
                .mapToInt(CacheNode::getSize)
                .sum();
    }
    
    public long getTotalMemoryUsage() {
        return nodes.values().stream()
                .mapToLong(CacheNode::getMemoryUsage)
                .sum();
    }
    
    public void clearAll() {
        nodes.values().forEach(CacheNode::clear);
    }
}
