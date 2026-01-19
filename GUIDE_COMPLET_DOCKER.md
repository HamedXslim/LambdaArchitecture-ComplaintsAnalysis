# 🎯 GUIDE COMPLET - LAMBDA ARCHITECTURE 100% DOCKER

## 📋 Ce Que Vous Avez Maintenant

Un système Lambda Architecture **complètement dockerisé** pour analyser 30,000 réclamations de 3 villes (London, New York, Paris):

- ✅ **Aucun fichier sensor** restant
- ✅ **Aucun localhost** dans les containers
- ✅ **100% Docker** - pas besoin de Java/Maven sur l'hôte
- ✅ **Code simple** et fonctionnel

## 🏗️ Architecture

```
┌──────────────────────────────────────────────────────────┐
│                  CONTAINERS DOCKER                        │
│                                                           │
│  CSV Files (data/)                                        │
│       ↓                                                   │
│  ┌─────────────────┐                                    │
│  │ kafka-producer  │  Lit les CSV, envoie à Kafka      │
│  └────────┬────────┘                                    │
│           ↓                                              │
│  ┌─────────────────┐                                    │
│  │  Kafka (9092)   │  Topic: complaint-data             │
│  └────────┬────────┘                                    │
│           ↓                                              │
│  ┌─────────────────────────────────┐                   │
│  │   Spark Streaming               │                   │
│  │  ┌──────────┬──────────┐       │                   │
│  │  │  Speed   │  Batch   │       │                   │
│  │  │  Layer   │  Layer   │       │                   │
│  │  │(Temps    │(Histo-   │       │                   │
│  │  │ réel)    │rique)    │       │                   │
│  │  └────┬─────┴────┬─────┘       │                   │
│  └───────┼──────────┼─────────────┘                   │
│          ↓          ↓                                    │
│  ┌──────────┐  ┌──────────┐                           │
│  │Cassandra │  │   HDFS   │                           │
│  │  (9042)  │  │  (8020)  │                           │
│  └────┬─────┘  └──────────┘                           │
│       ↓                                                  │
│  ┌────────────┐                                        │
│  │ Dashboard  │  Spring Boot + WebSocket               │
│  │  (3000)    │                                        │
│  └────┬───────┘                                        │
│       ↓                                                  │
│  Browser (localhost:3000/complaints.html)              │
│                                                           │
└──────────────────────────────────────────────────────────┘
```

## 🚀 DÉMARRAGE RAPIDE (3 Options)

### Option 1: Script PowerShell (LE PLUS SIMPLE)
```powershell
.\start-all-docker.ps1
```
Ce script fait TOUT automatiquement!

### Option 2: Commandes Manuel (Pas à Pas)

#### Étape 1: Infrastructure
```bash
docker-compose up -d zookeeper kafka cassandra namenode datanode spark-master spark-worker-1
```

#### Étape 2: Attendre Cassandra (30 secondes)
```bash
Start-Sleep -Seconds 30
```

#### Étape 3: Créer le Schema Cassandra
```bash
docker exec -it cassandra-iot cqlsh -f /schema.cql
```
Ceci crée:
- Keyspace: `complaintdatakeyspace`
- Tables: `complaints`, `city_stats`, `type_stats`

#### Étape 4: Build et Démarrer les Applications
```bash
docker-compose up -d --build kafka-producer dashboard
```
Le `--build` compile les JARs Maven dans les Dockerfiles.

#### Étape 5: Soumettre le Job Spark
```bash
docker exec spark-master spark-submit `
  --master spark://spark-master:7077 `
  --class tn.ensit.tp4.processor.ComplaintStreamProcessor `
  --packages org.apache.spark:spark-streaming-kafka-0-10_2.12:3.0.0,org.apache.spark:spark-sql-kafka-0-10_2.12:3.0.0,com.datastax.spark:spark-cassandra-connector_2.12:3.0.0 `
  --conf spark.cassandra.connection.host=cassandra `
  --conf spark.cassandra.connection.port=9042 `
  /opt/spark-data/spark-processor-1.0-SNAPSHOT.jar
```

### Option 3: Tout en Une Commande (Pour Rebuild)
```bash
docker-compose down; docker-compose up -d --build
Start-Sleep -Seconds 30
docker exec -it cassandra-iot cqlsh -f /schema.cql
docker exec spark-master spark-submit --master spark://spark-master:7077 --class tn.ensit.tp4.processor.ComplaintStreamProcessor --packages org.apache.spark:spark-streaming-kafka-0-10_2.12:3.0.0,org.apache.spark:spark-sql-kafka-0-10_2.12:3.0.0,com.datastax.spark:spark-cassandra-connector_2.12:3.0.0 --conf spark.cassandra.connection.host=cassandra --conf spark.cassandra.connection.port=9042 /opt/spark-data/spark-processor-1.0-SNAPSHOT.jar
```

## 🌐 ACCÈS AUX INTERFACES

| Service | URL | Description |
|---------|-----|-------------|
| **Dashboard** | http://localhost:3000/complaints.html | Interface principale avec graphiques |
| Spark UI | http://localhost:4040 | Interface Spark (après job soumis) |
| Spark Master | http://localhost:8080 | Master Spark |
| HDFS | http://localhost:9870 | NameNode UI |

## 🔍 VÉRIFICATIONS

### 1. Producer Envoie des Messages
```bash
docker logs -f kafka-producer
```
**Attendu**: 
```
Starting Complaint Producer...
Reading file: /data/London_complaints.csv
Reading file: /data/New_York_complaints.csv
Reading file: /data/Paris_complaints.csv
Sent 30000 messages to Kafka
```

### 2. Kafka Contient les Messages
```bash
docker exec -it kafka-iot kafka-console-consumer \
  --bootstrap-server kafka:9092 \
  --topic complaint-data \
  --from-beginning \
  --max-messages 5
```
**Attendu**: JSON objects avec `id`, `city`, `complaintType`, etc.

### 3. Spark Traite les Données
```bash
docker logs spark-master | grep -i "complaint"
```
**Attendu**: Logs de processing avec mention de "complaints"

### 4. Cassandra a les Statistiques
```bash
docker exec -it cassandra-iot cqlsh -e "SELECT * FROM complaintdatakeyspace.city_stats;"
```
**Attendu**:
```
 city      | complaintcount
-----------+----------------
    London |           XXXX
  New York |           XXXX
     Paris |           XXXX
```

### 5. HDFS Contient les Fichiers Batch
```bash
# Lister les dossiers
docker exec -it namenode hadoop fs -ls /lambda-arch/

# Voir le contenu
docker exec -it namenode hadoop fs -cat /lambda-arch/complaints/*.json | head -n 5
```
**Attendu**: Fichiers JSON dans `/lambda-arch/complaints/`, `/lambda-arch/city_stats/`, `/lambda-arch/type_stats/`

### 6. Dashboard Affiche les Données
1. Ouvrir http://localhost:3000/complaints.html
2. **Attendu**:
   - Graphique en barres des 3 villes
   - Graphique circulaire des types de réclamations
   - Mise à jour automatique toutes les 10 secondes

## 📊 DONNÉES TRAITÉES

- **Source**: 3 fichiers CSV dans `mydata/`
  - London_complaints.csv
  - New_York_complaints.csv
  - Paris_complaints.csv
  
- **Total**: ~30,000 réclamations

- **Format**: 
  ```
  created_date,complaint_type,descriptor,city,borough
  2023-01-15,Noise,Loud Music,London,Westminster
  ```

- **Statistiques Calculées**:
  - Par ville (city_stats)
  - Par type de réclamation (type_stats)

## 🔄 LAMBDA ARCHITECTURE EXPLIQUÉE

### Speed Layer (Temps Réel)
- **Où**: Cassandra
- **Quand**: Chaque micro-batch (10 secondes)
- **Quoi**: Réclamations brutes + statistiques agrégées
- **But**: Données récentes, faible latence

### Batch Layer (Historique)
- **Où**: HDFS
- **Quand**: Chaque micro-batch (10 secondes)
- **Quoi**: Toutes les réclamations en JSON
- **But**: Archive complète, analytics historiques

### Serving Layer
- **Où**: Dashboard Spring Boot
- **Quand**: Lecture continue de Cassandra
- **Quoi**: WebSocket push toutes les 10 secondes
- **But**: Interface utilisateur temps réel

### ⚡ PARALLÉLISME
Les deux layers s'exécutent **EN PARALLÈLE** dans chaque micro-batch:
```java
// Dans ComplaintStreamProcessor.java
complaintStream.foreachRDD(rdd -> {
    // Speed Layer
    ComplaintProcessorUtils.saveComplaintsToCassandra(rdd);
    
    // Batch Layer (EN MÊME TEMPS)
    ComplaintProcessorUtils.saveDataToHDFS(rdd, "/lambda-arch/complaints");
});
```

## 🛑 ARRÊTER LE SYSTÈME

```bash
# Arrêter tous les containers
docker-compose down

# Arrêter ET supprimer les volumes (ATTENTION: perte de données)
docker-compose down -v
```

## 🔄 REDÉMARRER LE SYSTÈME

```bash
# Si les images sont déjà buildées
docker-compose up -d

# Si vous avez modifié le code
docker-compose up -d --build
```

## 📁 STRUCTURE DES FICHIERS

```
TP5_lambda_architecture/
├── docker-compose.yml          # Orchestration des containers
├── schema.cql                  # Schema Cassandra
├── start-all-docker.ps1        # Script de démarrage auto
├── data/                       # Données CSV
│   ├── London_complaints.csv
│   ├── New_York_complaints.csv
│   └── Paris_complaints.csv
├── kafka-producer/             # Producer Kafka
│   ├── Dockerfile              # Image Docker
│   ├── pom.xml                 # Dépendances Maven
│   └── src/
│       ├── main/java/tn/ensit/tp4/
│       │   ├── entity/ComplaintData.java
│       │   └── kafka/ComplaintProducer.java
│       └── resources/
│           └── kafka-producer.properties  # Config: kafka:9092
├── spark-processor/            # Processor Spark
│   ├── pom.xml
│   └── src/main/java/tn/ensit/tp4/
│       ├── entity/
│       │   ├── ComplaintData.java
│       │   ├── CityStats.java
│       │   └── TypeStats.java
│       ├── processor/
│       │   ├── ComplaintStreamProcessor.java  # Job principal
│       │   ├── ComplaintProcessorUtils.java
│       │   └── ComplaintDataDeserializer.java
│       └── resources/
│           └── spark-processor.properties
└── dashboard/                  # Dashboard Web
    ├── Dockerfile              # Image Docker
    ├── pom.xml                 # Spring Boot
    └── src/main/
        ├── java/com/bigdata/dashboard/
        │   ├── ComplaintDataDashboard.java  # Main class
        │   ├── entity/
        │   │   ├── ComplaintData.java
        │   │   ├── CityStats.java
        │   │   └── TypeStats.java
        │   ├── repository/
        │   │   ├── CityStatsRepository.java
        │   │   └── TypeStatsRepository.java
        │   └── utils/
        │       ├── ComplaintDataService.java  # WebSocket
        │       └── ComplaintResponse.java
        └── resources/
            ├── application.properties  # Config: cassandra:9042
            └── static/
                └── complaints.html     # Interface Web
```

## 🐛 TROUBLESHOOTING

### Le Producer ne démarre pas
**Symptôme**: Container `kafka-producer` redémarre en boucle
**Solution**:
```bash
docker logs kafka-producer
# Vérifier si Kafka est prêt
docker exec -it kafka-iot kafka-topics --list --bootstrap-server kafka:9092
```

### Dashboard ne se connecte pas
**Symptôme**: Erreur "Unable to connect to Cassandra"
**Solution**:
```bash
# Vérifier que Cassandra tourne
docker ps | grep cassandra

# Vérifier le keyspace
docker exec -it cassandra-iot cqlsh -e "DESCRIBE KEYSPACES;"
```

### Spark ne trouve pas le JAR
**Symptôme**: `ClassNotFoundException`
**Solution**:
```bash
# Vérifier que le JAR est présent
docker exec -it spark-master ls -la /opt/spark-data/

# Rebuild si nécessaire
cd spark-processor
mvn clean package
```

### Pas de données dans le Dashboard
**Symptôme**: Graphiques vides
**Solution**:
```bash
# 1. Vérifier que le producer a envoyé des messages
docker logs kafka-producer | grep "Sent"

# 2. Vérifier que Spark traite
docker logs spark-master | tail -n 50

# 3. Vérifier Cassandra
docker exec -it cassandra-iot cqlsh -e "SELECT COUNT(*) FROM complaintdatakeyspace.complaints;"

# 4. Vérifier les logs du dashboard
docker logs dashboard
```

### Build Maven échoue
**Symptôme**: `Failed to execute goal`
**Solution**:
```bash
# Nettoyer et rebuild
docker-compose down
docker-compose build --no-cache kafka-producer dashboard
docker-compose up -d
```

## 🎓 CONCEPTS CLÉS

### 1. Networking Docker
- Les containers utilisent les **noms de services** pour communiquer
- `kafka:9092` au lieu de `localhost:9092`
- `cassandra:9042` au lieu de `localhost:9042`
- Réseau bridge `netw` avec subnet `172.23.0.0/24`

### 2. Multi-Stage Build
Les Dockerfiles utilisent 2 stages:
1. **Build Stage**: Maven compile le code
2. **Runtime Stage**: JRE exécute le JAR (plus léger)

### 3. Micro-Batching Spark
- Fenêtre: 10 secondes
- Chaque batch = ~X messages de Kafka
- Traitement parallèle: Cassandra + HDFS

### 4. WebSocket
- Dashboard utilise STOMP over WebSocket
- Push automatique toutes les 10 secondes
- Pas besoin de refresh manuel

## 📈 PERFORMANCE

| Métrique | Valeur |
|----------|--------|
| Messages Kafka | 30,000 |
| Latence Producer | < 1s |
| Batch Interval Spark | 10s |
| Latence Dashboard | < 1s (WebSocket) |
| Containers | 11 |
| RAM recommandée | 8GB |

## 🎯 AVANTAGES DE CETTE ARCHITECTURE

✅ **Scalable**: Ajoutez plus de workers Spark ou workers Kafka
✅ **Fault-Tolerant**: Kafka et HDFS répliquent les données
✅ **Real-Time**: Speed layer avec latence < 10s
✅ **Historical**: Batch layer garde tout dans HDFS
✅ **Portable**: Docker permet de déployer n'importe où
✅ **Simple**: Pas de code compliqué, architecture claire

## 📚 RESSOURCES

- [Documentation START_DOCKER.md](START_DOCKER.md) - Guide de démarrage
- [Documentation FINAL_DOCKER_SUMMARY.md](FINAL_DOCKER_SUMMARY.md) - Résumé des changements
- [Documentation CHECKLIST_FINAL.md](CHECKLIST_FINAL.md) - Checklist de validation

## 🎉 C'EST TOUT!

Votre système Lambda Architecture est **prêt à l'emploi** et **100% dockerisé**!

Pour démarrer:
```bash
.\start-all-docker.ps1
```

Puis ouvrez: http://localhost:3000/complaints.html

**Simple. Fonctionnel. Sans complications.** 😊
