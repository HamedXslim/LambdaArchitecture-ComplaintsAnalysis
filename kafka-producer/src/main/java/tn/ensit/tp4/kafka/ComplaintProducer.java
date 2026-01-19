package tn.ensit.tp4.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import tn.ensit.tp4.entity.ComplaintData;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import java.util.UUID;

public class ComplaintProducer {

    public static void main(String[] args) throws Exception {
        
        // Load properties
        Properties props = new Properties();
        try (InputStream input = ComplaintProducer.class.getClassLoader()
                .getResourceAsStream("kafka-producer.properties")) {
            props.load(input);
        }

        String topic = props.getProperty("tn.ensit.tp4.topic");
        String bootstrapServers = props.getProperty("tn.ensit.tp4.brokerlist");

        // Kafka producer properties
        Properties kafkaProps = new Properties();
        kafkaProps.put("bootstrap.servers", bootstrapServers);
        kafkaProps.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        kafkaProps.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        kafkaProps.put("acks", "all");

        KafkaProducer<String, String> producer = new KafkaProducer<>(kafkaProps);
        ObjectMapper mapper = new ObjectMapper();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        System.out.println("Starting Complaint Producer...");
        System.out.println("Topic: " + topic);
        System.out.println("Bootstrap Servers: " + bootstrapServers);

        // CSV files to read (Docker mounted volume)
        String[] csvFiles = {
            "/data/London_complaints.csv",
            "/data/New_York_complaints.csv",
            "/data/Paris_complaints.csv"
        };

        int messageCount = 0;
        
        // Read and send data from each CSV file
        for (String csvFile : csvFiles) {
            System.out.println("Reading file: " + csvFile);
            
            try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
                String line;
                boolean isHeader = true;
                
                while ((line = br.readLine()) != null) {
                    // Skip header
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }

                    try {
                        // Parse CSV: created_date,complaint_type,descriptor,city,borough,latitude,longitude
                        String[] fields = line.split(",");
                        
                        if (fields.length >= 4) {
                            String createdDate = fields[0].trim();
                            String complaintType = fields[1].trim();
                            String descriptor = fields[2].trim();
                            String city = fields[3].trim();
                            String borough = fields.length > 4 ? fields[4].trim() : "Unknown";

                            // Parse date and add current time
                            Date timestamp;
                            try {
                                timestamp = sdf.parse(createdDate);
                            } catch (Exception e) {
                                timestamp = new Date();
                            }

                            // Create ComplaintData object
                            ComplaintData complaint = new ComplaintData(
                                UUID.randomUUID().toString(),
                                city,
                                complaintType,
                                descriptor,
                                borough,
                                timestamp
                            );

                            // Convert to JSON and send to Kafka
                            String json = mapper.writeValueAsString(complaint);
                            ProducerRecord<String, String> record = new ProducerRecord<>(topic, 
                                complaint.getId(), json);
                            
                            producer.send(record);
                            messageCount++;

                            if (messageCount % 10 == 0) {
                                System.out.println("Sent " + messageCount + " complaints...");
                            }

                            // Sleep to simulate real-time streaming
                            Thread.sleep(100); // Send one complaint every 100ms (10 per second)
                        }
                    } catch (Exception e) {
                        System.err.println("Error processing line: " + line);
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                System.err.println("Error reading file: " + csvFile);
                e.printStackTrace();
            }
        }

        System.out.println("Total complaints sent: " + messageCount);
        producer.close();
    }
}
