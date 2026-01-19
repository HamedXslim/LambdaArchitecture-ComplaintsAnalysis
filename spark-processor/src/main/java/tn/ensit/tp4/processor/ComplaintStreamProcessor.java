package tn.ensit.tp4.processor;

import java.util.*;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.streaming.Durations;
import org.apache.spark.streaming.api.java.*;
import org.apache.spark.streaming.kafka010.*;

import tn.ensit.tp4.entity.ComplaintData;
import tn.ensit.tp4.entity.CityStats;
import tn.ensit.tp4.entity.TypeStats;
import tn.ensit.tp4.util.ComplaintDataDeserializer;
import tn.ensit.tp4.util.PropertyFileReader;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;

public class ComplaintStreamProcessor {

    public static void main(String[] args) throws Exception {

        String file = "spark-processor.properties";
        Properties prop = PropertyFileReader.readPropertyFile(file);

        SparkConf conf = ComplaintProcessorUtils.getSparkConf(prop);

        JavaStreamingContext streamingContext = new JavaStreamingContext(conf, Durations.seconds(10));
        JavaSparkContext sc = streamingContext.sparkContext();

        // Checkpoint disabled due to HDFS safe mode issues
        //streamingContext.checkpoint(prop.getProperty("tn.ensit.tp4.spark.checkpoint.dir"));

        Map<String, Object> kafkaParams = new HashMap<>();
        kafkaParams.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, prop.getProperty("tn.ensit.tp4.brokerlist"));
        kafkaParams.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        kafkaParams.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ComplaintDataDeserializer.class);
        kafkaParams.put(ConsumerConfig.GROUP_ID_CONFIG, prop.getProperty("tn.ensit.tp4.topic"));
        kafkaParams.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, prop.getProperty("tn.ensit.tp4.resetType"));
        kafkaParams.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);

        Collection<String> topics = Arrays.asList(prop.getProperty("tn.ensit.tp4.topic"));

        JavaInputDStream<ConsumerRecord<String, ComplaintData>> stream = KafkaUtils.createDirectStream(streamingContext,
                LocationStrategies.PreferConsistent(),
                ConsumerStrategies.<String, ComplaintData>Subscribe(topics, kafkaParams));

        JavaDStream<ComplaintData> complaintStream = stream.map(v -> {
            return v.value();
        });

        complaintStream.print();

        // SPEED LAYER: Save complaints to Cassandra in real-time
        ComplaintProcessorUtils.saveComplaintsToCassandra(complaintStream);

        // Calculate and save city statistics
        JavaDStream<CityStats> cityStatsStream = ComplaintProcessorUtils.calculateCityStats(complaintStream);
        cityStatsStream.print();
        ComplaintProcessorUtils.saveCityStatsToCassandra(cityStatsStream);

        // Calculate and save type statistics
        JavaDStream<TypeStats> typeStatsStream = ComplaintProcessorUtils.calculateTypeStats(complaintStream);
        typeStatsStream.print();
        ComplaintProcessorUtils.saveTypeStatsToCassandra(typeStatsStream);

        // BATCH LAYER: Save data to HDFS for historical analysis
        SparkSession sparkSession = SparkSession.builder().config(conf).getOrCreate();
        String saveFile = prop.getProperty("tn.ensit.tp4.hdfs") + "complaint-data";
        System.out.println("Persisting to HDFS: " + saveFile);
        ComplaintProcessorUtils.saveDataToHDFS(complaintStream, saveFile, sparkSession);

        streamingContext.start();
        streamingContext.awaitTermination();
    }
}
