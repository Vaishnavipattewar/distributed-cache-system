-- Create database
CREATE DATABASE IF NOT EXISTS distributed_cache_db;
USE distributed_cache_db;

-- Table for storing original data source
CREATE TABLE IF NOT EXISTS data_store (
    key_name VARCHAR(255) PRIMARY KEY,
    value_data TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table for logging cache operations
CREATE TABLE IF NOT EXISTS cache_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    key_name VARCHAR(255) NOT NULL,
    operation VARCHAR(50) NOT NULL,
    hit_or_miss VARCHAR(10),
    response_time_ms BIGINT,
    node_name VARCHAR(50),
    INDEX idx_timestamp (timestamp),
    INDEX idx_key (key_name),
    INDEX idx_operation (operation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table for storing cache statistics
CREATE TABLE IF NOT EXISTS cache_stats (
    id INT PRIMARY KEY DEFAULT 1,
    total_requests BIGINT DEFAULT 0,
    hits BIGINT DEFAULT 0,
    misses BIGINT DEFAULT 0,
    evictions BIGINT DEFAULT 0,
    avg_response_time DOUBLE DEFAULT 0.0,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_id CHECK (id = 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Initialize cache_stats with a single row
INSERT INTO cache_stats (id, total_requests, hits, misses, evictions, avg_response_time)
VALUES (1, 0, 0, 0, 0, 0.0)
ON DUPLICATE KEY UPDATE id=id;

-- Insert sample data into data_store
INSERT INTO data_store (key_name, value_data) VALUES
('user:1001', '{"name":"Alice Smith","email":"alice@example.com","role":"Admin"}'),
('user:1002', '{"name":"Bob Johnson","email":"bob@example.com","role":"User"}'),
('user:1003', '{"name":"Charlie Brown","email":"charlie@example.com","role":"User"}'),
('product:2001', '{"name":"Laptop","price":1299.99,"stock":50}'),
('product:2002', '{"name":"Mouse","price":29.99,"stock":200}'),
('product:2003', '{"name":"Keyboard","price":79.99,"stock":150}'),
('order:3001', '{"orderId":"3001","userId":"1001","total":1329.98,"status":"Shipped"}'),
('order:3002', '{"orderId":"3002","userId":"1002","total":109.98,"status":"Processing"}'),
('config:app', '{"version":"1.0.0","debug":false,"maxConnections":100}'),
('config:db', '{"host":"localhost","port":3306,"pool":20}')
ON DUPLICATE KEY UPDATE value_data=VALUES(value_data);
