package com.cachesystem.distributedcache.service;

import com.cachesystem.distributedcache.cache.CacheNode;
import com.cachesystem.distributedcache.cache.DistributedCacheManager;
import com.cachesystem.distributedcache.entity.CacheLog;
import com.cachesystem.distributedcache.entity.CacheStats;
import com.cachesystem.distributedcache.entity.DataStore;
import com.cachesystem.distributedcache.model.CacheEntry;
import com.cachesystem.distributedcache.repository.CacheLogRepository;
import com.cachesystem.distributedcache.repository.CacheStatsRepository;
import com.cachesystem.distributedcache.repository.DataStoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CacheService {
    
    private final DistributedCacheManager cacheManager;
    private final DataStoreRepository dataStoreRepository;
    private final CacheLogRepository cacheLogRepository;
    private final CacheStatsRepository cacheStatsRepository;
    
    /**
     * Set a key-value pair in the cache
     */
    @Transactional
    public Map<String, Object> set(String key, String value, long ttl) {
        long startTime = System.currentTimeMillis();
        
        try {
            CacheEntry entry = new CacheEntry(key, value, ttl);
            String nodeName = cacheManager.getNodeForKey(key);
            cacheManager.put(key, entry);
            
            // Also update database
            DataStore dataStore = new DataStore();
            dataStore.setKeyName(key);
            dataStore.setValueData(value);
            dataStoreRepository.save(dataStore);
            
            long responseTime = System.currentTimeMillis() - startTime;
            
            // Log operation
            logOperation(key, "SET", null, responseTime, nodeName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("key", key);
            response.put("node", nodeName);
            response.put("responseTime", responseTime + "ms");
            
            return response;
            
        } catch (Exception e) {
            log.error("Error setting cache key: {}", key, e);
            throw new RuntimeException("Failed to set cache key", e);
        }
    }
    
    /**
     * Get a value from cache, fall back to database if not found
     */
    @Transactional
    public Map<String, Object> get(String key) {
        long startTime = System.currentTimeMillis();
        String nodeName = cacheManager.getNodeForKey(key);
        
        try {
            // Try cache first
            CacheEntry entry = cacheManager.get(key);
            
            if (entry != null) {
                // Cache HIT
                long responseTime = System.currentTimeMillis() - startTime;
                logOperation(key, "GET", "HIT", responseTime, nodeName);
                updateStats(true, responseTime);
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("key", key);
                response.put("value", entry.getValue());
                response.put("source", "CACHE");
                response.put("node", nodeName);
                response.put("responseTime", responseTime + "ms");
                
                return response;
            } else {
                // Cache MISS - fetch from database
                Optional<DataStore> dataStore = dataStoreRepository.findById(key);
                
                if (dataStore.isPresent()) {
                    String value = dataStore.get().getValueData();
                    
                    // Store in cache for future requests
                    CacheEntry newEntry = new CacheEntry(key, value, 3600); // Default 1 hour TTL
                    cacheManager.put(key, newEntry);
                    
                    long responseTime = System.currentTimeMillis() - startTime;
                    logOperation(key, "GET", "MISS", responseTime, nodeName);
                    updateStats(false, responseTime);
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("key", key);
                    response.put("value", value);
                    response.put("source", "DATABASE");
                    response.put("node", nodeName);
                    response.put("responseTime", responseTime + "ms");
                    
                    return response;
                } else {
                    // Not found anywhere
                    long responseTime = System.currentTimeMillis() - startTime;
                    logOperation(key, "GET", "MISS", responseTime, nodeName);
                    updateStats(false, responseTime);
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("key", key);
                    response.put("message", "Key not found");
                    response.put("responseTime", responseTime + "ms");
                    
                    return response;
                }
            }
            
        } catch (Exception e) {
            log.error("Error getting cache key: {}", key, e);
            throw new RuntimeException("Failed to get cache key", e);
        }
    }
    
    /**
     * Delete a key from cache
     */
    @Transactional
    public Map<String, Object> delete(String key) {
        long startTime = System.currentTimeMillis();
        String nodeName = cacheManager.getNodeForKey(key);
        
        try {
            boolean deleted = cacheManager.delete(key);
            long responseTime = System.currentTimeMillis() - startTime;
            
            logOperation(key, "DELETE", null, responseTime, nodeName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", deleted);
            response.put("key", key);
            response.put("node", nodeName);
            response.put("responseTime", responseTime + "ms");
            
            return response;
            
        } catch (Exception e) {
            log.error("Error deleting cache key: {}", key, e);
            throw new RuntimeException("Failed to delete cache key", e);
        }
    }
    
    /**
     * Get cache statistics
     */
    public Map<String, Object> getStats() {
        CacheStats stats = cacheStatsRepository.findById(1)
                .orElse(new CacheStats());
        
        // Update evictions from cache manager
        stats.setEvictions(cacheManager.getTotalEvictions());
        cacheStatsRepository.save(stats);
        
        Map<String, Object> response = new HashMap<>();
        response.put("totalRequests", stats.getTotalRequests());
        response.put("hits", stats.getHits());
        response.put("misses", stats.getMisses());
        response.put("evictions", stats.getEvictions());
        response.put("hitRate", calculateHitRate(stats.getHits(), stats.getTotalRequests()));
        response.put("missRate", calculateMissRate(stats.getMisses(), stats.getTotalRequests()));
        response.put("avgResponseTime", String.format("%.2f", stats.getAvgResponseTime()) + "ms");
        
        return response;
    }
    
    /**
     * Get node information
     */
    public List<Map<String, Object>> getNodes() {
        List<Map<String, Object>> nodeList = new ArrayList<>();
        
        for (Map.Entry<String, CacheNode> entry : cacheManager.getNodes().entrySet()) {
            CacheNode node = entry.getValue();
            
            Map<String, Object> nodeInfo = new HashMap<>();
            nodeInfo.put("name", node.getNodeName());
            nodeInfo.put("size", node.getSize());
            nodeInfo.put("capacity", node.getCapacity());
            nodeInfo.put("evictionPolicy", node.getEvictionPolicy());
            nodeInfo.put("memoryUsage", formatBytes(node.getMemoryUsage()));
            nodeInfo.put("evictions", node.getEvictionCount());
            nodeInfo.put("utilizationPercent", 
                String.format("%.1f", (node.getSize() * 100.0 / node.getCapacity())));
            
            nodeList.add(nodeInfo);
        }
        
        return nodeList;
    }
    
    /**
     * Get recent activity logs
     */
    public List<CacheLog> getRecentLogs() {
        return cacheLogRepository.findRecent50Logs();
    }
    
    private void logOperation(String key, String operation, String hitOrMiss, 
                             long responseTime, String nodeName) {
        try {
            CacheLog log = new CacheLog();
            log.setKeyName(key);
            log.setOperation(operation);
            log.setHitOrMiss(hitOrMiss);
            log.setResponseTimeMs(responseTime);
            log.setNodeName(nodeName);
            cacheLogRepository.save(log);
        } catch (Exception e) {
            log.error("Error logging operation", e);
        }
    }
    
    private void updateStats(boolean isHit, long responseTime) {
        try {
            CacheStats stats = cacheStatsRepository.findById(1)
                    .orElse(new CacheStats());
            
            stats.setTotalRequests(stats.getTotalRequests() + 1);
            
            if (isHit) {
                stats.setHits(stats.getHits() + 1);
            } else {
                stats.setMisses(stats.getMisses() + 1);
            }
            
            // Update average response time
            double currentAvg = stats.getAvgResponseTime();
            long totalRequests = stats.getTotalRequests();
            double newAvg = ((currentAvg * (totalRequests - 1)) + responseTime) / totalRequests;
            stats.setAvgResponseTime(newAvg);
            
            cacheStatsRepository.save(stats);
        } catch (Exception e) {
            log.error("Error updating stats", e);
        }
    }
    
    private String calculateHitRate(long hits, long total) {
        if (total == 0) return "0.0%";
        return String.format("%.1f%%", (hits * 100.0 / total));
    }
    
    private String calculateMissRate(long misses, long total) {
        if (total == 0) return "0.0%";
        return String.format("%.1f%%", (misses * 100.0 / total));
    }
    
    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }
}
