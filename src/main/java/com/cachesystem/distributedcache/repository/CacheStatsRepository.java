package com.cachesystem.distributedcache.repository;

import com.cachesystem.distributedcache.entity.CacheStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CacheStatsRepository extends JpaRepository<CacheStats, Integer> {
}
