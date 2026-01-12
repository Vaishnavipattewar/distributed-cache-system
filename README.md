# High-Speed Distributed Data Caching System

A full-stack Java Spring Boot web application demonstrating how distributed in-memory caching improves performance over traditional database access. The system implements LRU (Least Recently Used) and LFU (Least Frequently Used) eviction policies across three distributed cache nodes.

## 🚀 Features

- **Distributed Cache Architecture**: 3 cache nodes (Node A, B, C) with consistent hashing
- **Multiple Eviction Policies**: LRU and LFU algorithms for efficient memory management
- **Database Fallback**: Automatic MySQL database fallback on cache miss
- **Performance Monitoring**: Real-time statistics including hit rate, miss rate, and response times
- **Dark-Themed Dashboard**: Modern cloud monitoring-style UI with interactive charts
- **Activity Logging**: Complete audit trail of all cache operations
- **REST API**: Full REST API for cache operations

## 📋 System Architecture

### Cache Distribution
The system uses consistent hashing to distribute keys across three nodes:
- **Node A**: LRU eviction, 100 capacity
- **Node B**: LRU eviction, 100 capacity
- **Node C**: LFU eviction, 100 capacity

### Data Flow
1. Client requests a key
2. System calculates which node handles the key (via hash function)
3. Check cache node:
   - **Cache HIT**: Return immediately from memory
   - **Cache MISS**: Fetch from MySQL, store in cache, then return
4. Log operation and update statistics

### Technology Stack
- **Backend**: Java 17, Spring Boot 3.2.1
- **Cache**: Custom LRU/LFU implementations with thread-safe operations
- **Database**: MySQL 8.0+
- **Frontend**: HTML5, CSS3, JavaScript (Vanilla)
- **Charts**: Chart.js 4.4.0
- **Build Tool**: Maven

## 🛠️ Prerequisites

Before running the application, ensure you have:

1. **Java 17 or higher**
   ```bash
   java -version
   ```

2. **Maven 3.6 or higher**
   ```bash
   mvn -version
   ```

3. **MySQL 8.0 or higher**
   - Running on localhost:3306
   - Root credentials (or update application.properties)

## 📦 Installation & Setup

### 1. Clone/Navigate to Project
```bash
cd C:\Users\hp\Documents\distraibuted-cache-system
```

### 2. Configure Database
Update `src/main/resources/application.properties` with your MySQL credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/distributed_cache_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 3. Initialize Database
Run the SQL schema script to create tables and sample data:
```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```

Or manually execute in MySQL:
```sql
source C:/Users/hp/Documents/distributed-cache-system/src/main/resources/sql/schema.sql
```

### 4. Build the Project
```bash
mvn clean install
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

Or run the JAR file:
```bash
java -jar target/distributed-cache-system-1.0.0.jar
```

### 6. Access the Dashboard
Open your browser and navigate to:
```
http://localhost:8080
```

## 🔌 REST API Endpoints

### Set Cache Value
```http
POST /cache/set
Content-Type: application/json

{
  "key": "user:1001",
  "value": "{\"name\":\"John Doe\"}",
  "ttl": 3600
}
```

### Get Cache Value
```http
GET /cache/get/{key}

Example: GET /cache/get/user:1001
```

### Delete Cache Value
```http
DELETE /cache/delete/{key}

Example: DELETE /cache/delete/user:1001
```

### Get Statistics
```http
GET /cache/stats

Response:
{
  "totalRequests": 150,
  "hits": 120,
  "misses": 30,
  "evictions": 5,
  "hitRate": "80.0%",
  "missRate": "20.0%",
  "avgResponseTime": "2.45ms"
}
```

### Get Node Information
```http
GET /cache/nodes

Response:
[
  {
    "name": "Node_A",
    "size": 45,
    "capacity": 100,
    "evictionPolicy": "LRU",
    "memoryUsage": "45.00 KB",
    "evictions": 2,
    "utilizationPercent": "45.0"
  },
  ...
]
```

### Get Activity Logs
```http
GET /cache/logs

Returns the 50 most recent cache operations
```

## 📊 Database Schema

### data_store
Stores the original data source:
```sql
key_name VARCHAR(255) PRIMARY KEY
value_data TEXT
created_at TIMESTAMP
updated_at TIMESTAMP
```

### cache_logs
Logs all cache operations:
```sql
id BIGINT PRIMARY KEY
timestamp TIMESTAMP
key_name VARCHAR(255)
operation VARCHAR(50)  -- SET, GET, DELETE
hit_or_miss VARCHAR(10)  -- HIT, MISS
response_time_ms BIGINT
node_name VARCHAR(50)
```

### cache_stats
Aggregate statistics:
```sql
id INT PRIMARY KEY
total_requests BIGINT
hits BIGINT
misses BIGINT
evictions BIGINT
avg_response_time DOUBLE
last_updated TIMESTAMP
```

## 🎯 Testing the System

### Example Test Scenario

1. **Initial Cache Miss**
   ```bash
   curl http://localhost:8080/cache/get/user:1001
   # Source: DATABASE (cache miss)
   ```

2. **Subsequent Cache Hit**
   ```bash
   curl http://localhost:8080/cache/get/user:1001
   # Source: CACHE (cache hit - much faster!)
   ```

3. **Set New Value**
   ```bash
   curl -X POST http://localhost:8080/cache/set \
     -H "Content-Type: application/json" \
     -d '{"key":"test:key","value":"test value","ttl":300}'
   ```

4. **View Statistics**
   ```bash
   curl http://localhost:8080/cache/stats
   ```

## 🎨 Dashboard Features

### Overview Section
- Total requests counter
- Cache hits and hit rate
- Cache misses and miss rate
- Average response time
- Hit vs Miss doughnut chart
- Performance line chart

### Operations Section
- SET: Store key-value pairs with TTL
- GET: Retrieve values
- DELETE: Remove keys
- Real-time result display

### Nodes Section
- Live view of all 3 cache nodes
- Size and capacity utilization
- Memory usage statistics
- Eviction counts
- Visual progress bars

### Activity Logs Section
- Real-time operation logs
- Timestamp, key, operation type
- Hit/Miss indicators
- Response times
- Node assignments

## 🔧 Configuration Options

### Cache Settings (application.properties)
```properties
# Cache capacity per node (default: 100)
cache.default.capacity=100

# Default TTL in seconds (default: 3600)
cache.default.ttl=3600
```

### Database Connection Pool
Adjust in `application.properties`:
```properties
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
```

## 📈 Performance Comparison

### Without Cache (Direct Database)
- Average response time: ~50-100ms
- Database load: High
- Scalability: Limited

### With Distributed Cache
- Average response time: ~1-5ms (Cache Hit)
- Database load: Reduced by 70-90%
- Scalability: High (horizontal scaling)

## 🐛 Troubleshooting

### Database Connection Error
```
Error: Communications link failure
```
**Solution**: Ensure MySQL is running and credentials are correct in `application.properties`

### Port 8080 Already in Use
```
Error: Port 8080 is already in use
```
**Solution**: Change port in `application.properties`:
```properties
server.port=8081
```

### Maven Build Fails
```
Error: Java version mismatch
```
**Solution**: Ensure Java 17+ is installed and set as JAVA_HOME

## 📝 Project Structure

```
distributed-cache-system/
├── src/
│   ├── main/
│   │   ├── java/com/cachesystem/distributedcache/
│   │   │   ├── cache/              # Cache implementations
│   │   │   │   ├── LRUCache.java
│   │   │   │   ├── LFUCache.java
│   │   │   │   ├── CacheNode.java
│   │   │   │   └── DistributedCacheManager.java
│   │   │   ├── controller/         # REST controllers
│   │   │   ├── service/            # Business logic
│   │   │   ├── repository/         # Data access
│   │   │   ├── entity/             # JPA entities
│   │   │   ├── model/              # DTOs
│   │   │   └── DistributedCacheApplication.java
│   │   └── resources/
│   │       ├── static/             # Frontend files
│   │       │   ├── index.html
│   │       │   ├── style.css
│   │       │   └── app.js
│   │       ├── sql/                # Database scripts
│   │       └── application.properties
│   └── test/                       # Unit tests
├── pom.xml
└── README.md
```

## 🎓 Key Learning Objectives

This project demonstrates:
1. ✅ Distributed caching architecture
2. ✅ LRU and LFU eviction algorithms
3. ✅ Consistent hashing for key distribution
4. ✅ Thread-safe cache operations
5. ✅ Database fallback patterns
6. ✅ Performance monitoring and metrics
7. ✅ REST API design
8. ✅ Modern dark-themed UI design

## 🤝 Contributing

This is an educational project. Feel free to:
- Experiment with different eviction policies
- Add more cache nodes
- Implement different hashing algorithms
- Enhance the UI with more visualizations

## 📄 License

This project is for educational purposes.

## 👨‍💻 Author

Created as a demonstration of distributed caching systems.

---

**Happy Caching! 🚀**
