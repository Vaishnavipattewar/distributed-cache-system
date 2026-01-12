package com.cachesystem.distributedcache.repository;

import com.cachesystem.distributedcache.entity.DataStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DataStoreRepository extends JpaRepository<DataStore, String> {
}
