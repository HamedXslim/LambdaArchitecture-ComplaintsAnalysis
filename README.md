# Lambda Architecture - Complaints Analysis System

## 🎯 Project Overview

A **fully dockerized Lambda Architecture** implementation for real-time and batch processing of complaints data from three major cities: London, New York, and Paris. This system demonstrates modern big data processing with both speed and batch layers working in parallel.

### Key Features

- ✅ **100% Dockerized** - No local Java/Maven installation required
- ✅ **Real-time Processing** - Speed layer with 10-second micro-batches
- ✅ **Historical Archive** - Batch layer storing complete data in HDFS
- ✅ **Live Dashboard** - WebSocket-powered real-time visualization
- ✅ **Scalable Architecture** - Distributed processing with Spark and Kafka

## 📊 Data Overview

- **Dataset**: 30,000 complaint records
- **Cities**: London, New York, Paris
- **Fields**: created_date, complaint_type, descriptor, city, borough
- **Format**: CSV files processed in real-time

## 🏗️ Architecture Components

### Data Flow
```
CSV Files → Kafka Producer → Kafka Topic → Spark Streaming
                                               ├─► Speed Layer (Cassandra)
                                               └─► Batch Layer (HDFS)
                                                         ↓
                                              Dashboard (WebSocket)
                                                         ↓
                                                  Web Browser
```

### Docker Services

| Service | Container Name | Port(s) | Purpose |
|---------|---------------|---------|---------|
| Zookeeper | zookeeper-iot | 2181 | Kafka coordination |
| Kafka | kafka-iot | 9092, 29092 | Message broker |
| Cassandra | cassandra-iot | 9042 | Speed layer database |
| HDFS NameNode | namenode | 8020, 9870 | Batch layer metadata |
| HDFS DataNode | datanode | 50075, 50010 | Batch layer storage |
| Spark Master | spark-master | 7077, 8081, 4040 | Spark orchestration |
| Spark Worker | spark-worker-1 | 8082 | Spark processing |
| Kafka Producer | kafka-producer | - | CSV to Kafka ingestion |
| Dashboard | dashboard | 3000 | Web interface |

## 🚀 Quick Start

### Prerequisites
- Docker Desktop installed and running
- PowerShell (Windows) or Bash (Linux/Mac)
- At least 8GB RAM available for Docker

### One-Command Startup (Recommended)

```powershell
.\start-all-docker.ps1
```

This automated script will:
1. Start all infrastructure services
2. Wait for Cassandra initialization
3. Create the database schema
4. Build and start application containers
5. Submit the Spark processing job

### Manual Startup (Step-by-Step)

#### 1. Start Infrastructure Services
```bash
docker-compose up -d zookeeper kafka cassandra namenode datanode spark-master spark-worker-1
```

#### 2. Wait for Cassandra (30 seconds)
```bash
# Windows PowerShell
Start-Sleep -Seconds 30

# Linux/Mac
sleep 30
```

#### 3. Create Cassandra Schema
```bash
docker exec -it cassandra-iot cqlsh -f /schema.cql
```

#### 4. Build and Start Applications
```bash
docker-compose up -d --build kafka-producer dashboard
```

#### 5. Submit Spark Job
```bash
docker exec spark-master spark-submit \
  --master spark://spark-master:7077 \
  --class tn.enit.tp4.processor.ComplaintStreamProcessor \
  --packages org.apache.spark:spark-streaming-kafka-0-10_2.12:3.0.0,org.apache.spark:spark-sql-kafka-0-10_2.12:3.0.0,com.datastax.spark:spark-cassandra-connector_2.12:3.0.0 \
  --conf spark.cassandra.connection.host=cassandra \
  --conf spark.cassandra.connection.port=9042 \
  /opt/spark-data/spark-processor-1.0.0.jar
```

## 🌐 Access Points

- **Dashboard**: http://localhost:3000/complaints.html
- **Spark UI**: http://localhost:4040 (after job submission)
- **Spark Master UI**: http://localhost:8081
- **HDFS NameNode**: http://localhost:9870

## 📂 Project Structure

```
BigData-LambdaArchitecture-ComplaintsAnalysisSystem/
├── docker-compose.yml          # Container orchestration
├── schema.cql                  # Cassandra schema definition
├── ARCHITECTURE.txt            # Detailed architecture diagram
├── GUIDE_COMPLET_DOCKER.md    # Complete French guide
│
├── data/                       # CSV data files
│   ├── London_complaints.csv
│   ├── New_York_complaints.csv
│   └── Paris_complaints.csv
│
├── kafka-producer/             # Kafka producer application
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/tn/enit/tp4/
│           │   ├── entity/ComplaintData.java
│           │   └── kafka/
│           │       ├── ComplaintProducer.java
│           │       └── PropertyFileReader.java
│           └── resources/
│               └── kafka-producer.properties
│
├── spark-processor/            # Spark streaming processor
│   ├── pom.xml
│   └── src/main/
│       ├── java/tn/enit/tp4/
│       │   ├── entity/
│       │   │   ├── ComplaintData.java
│       │   │   ├── CityStats.java
│       │   │   ├── TypeStats.java
│       │   │   └── EnvironmentalScore.java
│       │   ├── processor/
│       │   │   ├── ComplaintStreamProcessor.java
│       │   │   ├── ComplaintProcessorUtils.java
│       │   │   └── ComplaintDataDeserializer.java
│       │   └── util/
│       │       └── PropertyFileReader.java
│       └── resources/
│           └── spark-processor.properties
│
└── dashboard/                  # Spring Boot dashboard
    ├── Dockerfile
    ├── pom.xml
    └── src/main/
        ├── java/com/bigdata/dashboard/
        │   ├── ComplaintDataDashboard.java
        │   ├── entity/
        │   │   ├── ComplaintData.java
        │   │   ├── CityStats.java
        │   │   ├── TypeStats.java
        │   │   └── EnvironmentalScore.java
        │   ├── repository/
        │   │   ├── CityStatsRepository.java
        │   │   ├── TypeStatsRepository.java
        │   │   └── EnvironmentalScoreRepository.java
        │   └── utils/
        │       ├── ComplaintDataService.java
        │       ├── ComplaintResponse.java
        │       └── WebSocketConfig.java
        └── resources/
            ├── application.properties
            └── static/
                ├── index.html
                └── complaints.html
```

## 🔍 Verification & Testing

### Check Kafka Producer
```bash
docker logs -f kafka-producer
```
Expected output:
```
Starting Complaint Producer...
Reading file: /data/London_complaints.csv
Reading file: /data/New_York_complaints.csv
Reading file: /data/Paris_complaints.csv
Sent 30000 messages to Kafka
```

### Check Kafka Messages
```bash
docker exec -it kafka-iot kafka-console-consumer \
  --bootstrap-server kafka:9092 \
  --topic complaint-data \
  --from-beginning \
  --max-messages 5
```

### Check Cassandra Data
```bash
docker exec -it cassandra-iot cqlsh -e "SELECT * FROM complaintdatakeyspace.city_stats;"
docker exec -it cassandra-iot cqlsh -e "SELECT * FROM complaintdatakeyspace.type_stats;"
```

### Check HDFS Storage
```bash
# List directories
docker exec -it namenode hadoop fs -ls /lambda-arch/

# View sample data
docker exec -it namenode hadoop fs -cat /lambda-arch/complaints/*.json | head -n 5
```

### Check Dashboard
Navigate to http://localhost:3000/complaints.html and verify:
- City statistics bar chart updating
- Complaint type pie chart displaying
- Real-time WebSocket updates every 10 seconds

## 🛑 Stopping the System

### Stop All Containers
```bash
docker-compose down
```

### Stop and Remove Data (Clean Restart)
```bash
docker-compose down -v
```

## 🔄 Restarting After Changes

### Code Changes Only
```bash
docker-compose up -d --build kafka-producer dashboard
```

### Full Rebuild
```bash
docker-compose down
docker-compose up -d --build
# Then repeat schema creation and Spark job submission
```

## 📊 Lambda Architecture Layers

### Speed Layer (Real-time)
- **Processing**: Spark Streaming with 10-second micro-batches
- **Storage**: Cassandra (NoSQL)
- **Latency**: < 10 seconds
- **Tables**: `complaints`, `city_stats`, `type_stats`

### Batch Layer (Historical)
- **Processing**: Same Spark job, parallel execution
- **Storage**: HDFS (Hadoop Distributed File System)
- **Purpose**: Complete data archive and historical analytics
- **Paths**: `/lambda-arch/complaints/`, `/lambda-arch/city_stats/`, `/lambda-arch/type_stats/`

### Serving Layer
- **Application**: Spring Boot with WebSocket
- **Data Source**: Reads from Cassandra (speed layer)
- **Update Frequency**: Every 10 seconds
- **Protocol**: STOMP over WebSocket

## 🔧 Troubleshooting

### Kafka Producer Restart Loop
Check logs: `docker logs kafka-producer`
- Ensure Kafka is running: `docker ps | grep kafka`
- Verify CSV files exist in `data/` folder

### Spark Job Not Processing
```bash
docker logs spark-master
docker exec -it spark-master ls -la /opt/spark-data/
```
Rebuild if needed:
```bash
cd spark-processor
mvn clean package
```

### Dashboard Shows No Data
1. Verify Cassandra has data (see verification commands above)
2. Check dashboard logs: `docker logs dashboard`
3. Ensure Cassandra IP is correct (172.23.0.6 in docker-compose.yml)

### Port Conflicts
If ports are already in use:
- Stop conflicting services or
- Modify ports in `docker-compose.yml`

## 📚 Additional Documentation

- [ARCHITECTURE.txt](ARCHITECTURE.txt) - Detailed ASCII architecture diagram
- [GUIDE_COMPLET_DOCKER.md](GUIDE_COMPLET_DOCKER.md) - Complete guide in French with troubleshooting

## 🎓 Learning Outcomes

This project demonstrates:
- Lambda Architecture principles (speed + batch layers)
- Apache Kafka for message streaming
- Apache Spark for distributed processing
- Cassandra for NoSQL storage
- HDFS for distributed file storage
- Spring Boot for web applications
- WebSocket for real-time communication
- Docker containerization and orchestration

## 📝 License

Educational project for big data and distributed systems learning.

## 🤝 Contributing

This is an educational project. Feel free to fork and modify for your learning purposes.

---

**Happy Learning! 🚀**
- [ARCHITECTURE.txt](ARCHITECTURE.txt) - Architecture diagram with Docker names

## 🔍 Key Features

✅ 100% Dockerized (no localhost in containers)
✅ Parallel Speed + Batch layers
✅ Real-time dashboard with WebSocket
✅ 10-second micro-batch processing
✅ Complete data persistence (Cassandra + HDFS)

## 🌐 Access Points

| Service | URL |
|---------|-----|
| Dashboard | http://localhost:3000/complaints.html |
| Spark UI | http://localhost:4040 |
| Spark Master | http://localhost:8080 |
| HDFS | http://localhost:9870 |



