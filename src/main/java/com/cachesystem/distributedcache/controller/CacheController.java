package com.cachesystem.distributedcache.controller;

import com.cachesystem.distributedcache.entity.CacheLog;
import com.cachesystem.distributedcache.service.CacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cache")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CacheController {
    
    private final CacheService cacheService;
    
    /**
     * POST /cache/set - Store a key-value pair
     */
    @PostMapping("/set")
    public ResponseEntity<Map<String, Object>> set(@RequestBody Map<String, Object> request) {
        String key = (String) request.get("key");
        String value = (String) request.get("value");
        long ttl = request.containsKey("ttl") ? 
            Long.parseLong(request.get("ttl").toString()) : 3600;
        
        Map<String, Object> response = cacheService.set(key, value, ttl);
        return ResponseEntity.ok(response);
    }
    
    /**
     * GET /cache/get/{key} - Retrieve a value by key
     */
    @GetMapping("/get/{key}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable String key) {
        Map<String, Object> response = cacheService.get(key);
        return ResponseEntity.ok(response);
    }
    
    /**
     * DELETE /cache/delete/{key} - Delete a key from cache
     */
    @DeleteMapping("/delete/{key}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable String key) {
        Map<String, Object> response = cacheService.delete(key);
        return ResponseEntity.ok(response);
    }
    
    /**
     * GET /cache/stats - Get cache statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = cacheService.getStats();
        return ResponseEntity.ok(stats);
    }
    
    /**
     * GET /cache/nodes - Get node information
     */
    @GetMapping("/nodes")
    public ResponseEntity<List<Map<String, Object>>> getNodes() {
        List<Map<String, Object>> nodes = cacheService.getNodes();
        return ResponseEntity.ok(nodes);
    }
    
    /**
     * GET /cache/logs - Get recent activity logs
     */
    @GetMapping("/logs")
    public ResponseEntity<List<CacheLog>> getLogs() {
        List<CacheLog> logs = cacheService.getRecentLogs();
        return ResponseEntity.ok(logs);
    }
}
