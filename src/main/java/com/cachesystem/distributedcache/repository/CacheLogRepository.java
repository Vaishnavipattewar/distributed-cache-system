package com.cachesystem.distributedcache.repository;

import com.cachesystem.distributedcache.entity.CacheLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CacheLogRepository extends JpaRepository<CacheLog, Long> {
    
    @Query(value = "SELECT * FROM cache_logs ORDER BY timestamp DESC LIMIT 50", nativeQuery = true)
    List<CacheLog> findRecent50Logs();
}
