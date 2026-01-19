package tn.ensit.tp4.entity;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

public class ComplaintData implements Serializable {

    private String id;
    private String city;
    private String complaintType;
    private String descriptor;
    private String borough;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date timestamp;

    public ComplaintData() {
    }

    public ComplaintData(String id, String city, String complaintType, String descriptor, 
                        String borough, Date timestamp) {
        this.id = id;
        this.city = city;
        this.complaintType = complaintType;
        this.descriptor = descriptor;
        this.borough = borough;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getComplaintType() {
        return complaintType;
    }

    public void setComplaintType(String complaintType) {
        this.complaintType = complaintType;
    }

    public String getDescriptor() {
        return descriptor;
    }

    public void setDescriptor(String descriptor) {
        this.descriptor = descriptor;
    }

    public String getBorough() {
        return borough;
    }

    public void setBorough(String borough) {
        this.borough = borough;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "ComplaintData{" +
                "id='" + id + '\'' +
                ", city='" + city + '\'' +
                ", complaintType='" + complaintType + '\'' +
                ", descriptor='" + descriptor + '\'' +
                ", borough='" + borough + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
