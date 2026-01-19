package tn.ensit.tp4.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Deserializer;
import tn.ensit.tp4.entity.ComplaintData;

import java.util.Map;

public class ComplaintDataDeserializer implements Deserializer<ComplaintData> {

    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
    }

    @Override
    public ComplaintData deserialize(String topic, byte[] bytes) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(bytes, ComplaintData.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void close() {
    }
}
