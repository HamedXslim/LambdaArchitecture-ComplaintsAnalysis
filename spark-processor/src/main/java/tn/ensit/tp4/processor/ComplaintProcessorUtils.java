package tn.ensit.tp4.processor;

import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaPairRDD;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.sql.*;
import org.apache.spark.streaming.api.java.JavaDStream;
import tn.ensit.tp4.entity.ComplaintData;
import tn.ensit.tp4.entity.CityStats;
import tn.ensit.tp4.entity.TypeStats;
import com.datastax.spark.connector.japi.CassandraJavaUtil;
import scala.Tuple2;

import static com.datastax.spark.connector.japi.CassandraStreamingJavaUtil.javaFunctions;

import java.util.HashMap;
import java.util.Properties;

public class ComplaintProcessorUtils {

    // Get the Spark Configuration from properties
    public static SparkConf getSparkConf(Properties prop) {
        SparkConf sparkConf = new SparkConf()
                .setAppName(prop.getProperty("tn.ensit.tp4.spark.app.name"))
                .setMaster(prop.getProperty("tn.ensit.tp4.spark.master"))
                .set("spark.cassandra.connection.host", prop.getProperty("tn.ensit.tp4.cassandra.host"))
                .set("spark.cassandra.connection.port", prop.getProperty("tn.ensit.tp4.cassandra.port"))
                .set("spark.cassandra.auth.username", prop.getProperty("tn.ensit.tp4.cassandra.username"))
                .set("spark.cassandra.auth.password", prop.getProperty("tn.ensit.tp4.cassandra.password"))
                .set("spark.cassandra.connection.keep_alive_ms", prop.getProperty("tn.ensit.tp4.cassandra.keep_alive"));

        // If running locally, configure Spark driver
        if ("local".equals(prop.getProperty("tn.ensit.tp4.env"))) {
            sparkConf.set("spark.driver.bindAddress", "127.0.0.1");
        }
        return sparkConf;
    }

    // Save Complaint data to Cassandra
    public static void saveComplaintsToCassandra(final JavaDStream<ComplaintData> dataStream) {
        System.out.println("Saving Complaints to Cassandra...");

        // Map Cassandra table columns
        HashMap<String, String> columnNameMappings = new HashMap<>();
        columnNameMappings.put("id", "id");
        columnNameMappings.put("city", "city");
        columnNameMappings.put("complaintType", "complainttype");
        columnNameMappings.put("descriptor", "descriptor");
        columnNameMappings.put("borough", "borough");
        columnNameMappings.put("timestamp", "timestamp");

        // Save data to Cassandra
        javaFunctions(dataStream).writerBuilder("complaintdatakeyspace", "complaints",
                CassandraJavaUtil.mapToRow(ComplaintData.class, columnNameMappings)).saveToCassandra();
    }

    // Save City Stats to Cassandra
    public static void saveCityStatsToCassandra(final JavaDStream<CityStats> dataStream) {
        System.out.println("Saving City Stats to Cassandra...");

        // Map Cassandra table columns
        HashMap<String, String> columnNameMappings = new HashMap<>();
        columnNameMappings.put("city", "city");
        columnNameMappings.put("complaintCount", "complaintcount");

        // Save data to Cassandra
        javaFunctions(dataStream).writerBuilder("complaintdatakeyspace", "city_stats",
                CassandraJavaUtil.mapToRow(CityStats.class, columnNameMappings)).saveToCassandra();
    }

    // Save Type Stats to Cassandra
    public static void saveTypeStatsToCassandra(final JavaDStream<TypeStats> dataStream) {
        System.out.println("Saving Type Stats to Cassandra...");

        // Map Cassandra table columns
        HashMap<String, String> columnNameMappings = new HashMap<>();
        columnNameMappings.put("complaintType", "complainttype");
        columnNameMappings.put("complaintCount", "complaintcount");

        // Save data to Cassandra
        javaFunctions(dataStream).writerBuilder("complaintdatakeyspace", "type_stats",
                CassandraJavaUtil.mapToRow(TypeStats.class, columnNameMappings)).saveToCassandra();
    }

    // Calculate City Statistics
    public static JavaDStream<CityStats> calculateCityStats(JavaDStream<ComplaintData> complaintStream) {
        return complaintStream
            .mapToPair(complaint -> new Tuple2<>(complaint.getCity(), 1L))
            .reduceByKey((a, b) -> a + b)
            .map(tuple -> new CityStats(tuple._1, tuple._2));
    }

    // Calculate Type Statistics
    public static JavaDStream<TypeStats> calculateTypeStats(JavaDStream<ComplaintData> complaintStream) {
        return complaintStream
            .mapToPair(complaint -> new Tuple2<>(complaint.getComplaintType(), 1L))
            .reduceByKey((a, b) -> a + b)
            .map(tuple -> new TypeStats(tuple._1, tuple._2));
    }

    // Save data to HDFS
    public static void saveDataToHDFS(final JavaDStream<ComplaintData> dataStream, String saveFile, SparkSession sql) {
        System.out.println("Saving Complaints to HDFS...");

        dataStream.foreachRDD(rdd -> {
            if (rdd.isEmpty()) {
                return;
            }

            // Create DataFrame from RDD
            Dataset<Row> dataFrame = sql.createDataFrame(rdd, ComplaintData.class)
                    .selectExpr("id", "city", "complaintType", "descriptor", "borough", "timestamp");

            dataFrame.printSchema();

            // Write to Parquet format
            dataFrame.write()
                    .mode(SaveMode.Append)
                    .parquet(saveFile);

            System.out.println("Data persisted to HDFS: " + saveFile);
            
            // BATCH LAYER: Calculate Environmental Impact Scores from HDFS data
            calculateAndSaveEnvironmentalScores(sql, saveFile);
        });
    }

    // Calculate Environmental Impact Scores (Batch Layer Analysis)
    public static void calculateAndSaveEnvironmentalScores(SparkSession spark, String hdfsPath) {
        System.out.println("Calculating Environmental Impact Scores from HDFS...");
        
        try {
            // Read all historical data from HDFS
            Dataset<Row> allComplaints = spark.read().parquet(hdfsPath);
            
            if (allComplaints.isEmpty()) {
                System.out.println("No data in HDFS yet, skipping environmental score calculation");
                return;
            }

            // Calculate impact scores by borough
            // ASB Environmental = 5 points (high impact)
            // ASB Nuisance = 3 points (medium impact)  
            // ASB Personal = 1 point (low impact)
            Dataset<Row> boroughScores = allComplaints
                .groupBy("city", "borough")
                .agg(
                    org.apache.spark.sql.functions.count("*").alias("total_complaints"),
                    org.apache.spark.sql.functions.sum(
                        org.apache.spark.sql.functions.when(
                            org.apache.spark.sql.functions.col("complaintType").equalTo("ASB Environmental"), 5
                        ).when(
                            org.apache.spark.sql.functions.col("complaintType").equalTo("ASB Nuisance"), 3
                        ).otherwise(1)
                    ).alias("weighted_score"),
                    org.apache.spark.sql.functions.sum(
                        org.apache.spark.sql.functions.when(
                            org.apache.spark.sql.functions.col("complaintType").equalTo("ASB Environmental"), 1
                        ).otherwise(0)
                    ).alias("high_impact_count"),
                    org.apache.spark.sql.functions.sum(
                        org.apache.spark.sql.functions.when(
                            org.apache.spark.sql.functions.col("complaintType").equalTo("ASB Nuisance"), 1
                        ).otherwise(0)
                    ).alias("medium_impact_count"),
                    org.apache.spark.sql.functions.sum(
                        org.apache.spark.sql.functions.when(
                            org.apache.spark.sql.functions.col("complaintType").equalTo("ASB Personal"), 1
                        ).otherwise(0)
                    ).alias("low_impact_count")
                )
                .withColumn("score", org.apache.spark.sql.functions.col("weighted_score")
                    .divide(org.apache.spark.sql.functions.col("total_complaints")))
                .withColumn("category", 
                    org.apache.spark.sql.functions.when(org.apache.spark.sql.functions.col("score").geq(4.0), "Critical")
                    .when(org.apache.spark.sql.functions.col("score").geq(3.0), "High Risk")
                    .when(org.apache.spark.sql.functions.col("score").geq(2.0), "Moderate")
                    .otherwise("Low Risk")
                )
                .withColumn("recommendation",
                    org.apache.spark.sql.functions.when(org.apache.spark.sql.functions.col("score").geq(4.0), 
                        "Immediate intervention required - Environmental degradation detected")
                    .when(org.apache.spark.sql.functions.col("score").geq(3.0), 
                        "Increase monitoring and enforcement")
                    .when(org.apache.spark.sql.functions.col("score").geq(2.0), 
                        "Community awareness programs recommended")
                    .otherwise("Maintain current policies")
                )
                .withColumnRenamed("borough", "location")
                .select("location", "city", "score", "total_complaints", 
                       "high_impact_count", "medium_impact_count", "low_impact_count",
                       "category", "recommendation");

            // Save to Cassandra
            HashMap<String, String> columnMappings = new HashMap<>();
            columnMappings.put("location", "location");
            columnMappings.put("city", "city");
            columnMappings.put("score", "score");
            columnMappings.put("total_complaints", "total_complaints");
            columnMappings.put("high_impact_count", "high_impact_count");
            columnMappings.put("medium_impact_count", "medium_impact_count");
            columnMappings.put("low_impact_count", "low_impact_count");
            columnMappings.put("category", "category");
            columnMappings.put("recommendation", "recommendation");

            boroughScores.write()
                .format("org.apache.spark.sql.cassandra")
                .option("keyspace", "complaintdatakeyspace")
                .option("table", "environmental_score")
                .mode(SaveMode.Overwrite)
                .save();

            System.out.println("Environmental scores calculated and saved to Cassandra!");
            boroughScores.show(10, false);

        } catch (Exception e) {
            System.out.println("Error calculating environmental scores: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
