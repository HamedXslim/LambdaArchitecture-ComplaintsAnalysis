package tn.ensit.tp4.entity;

import java.io.Serializable;

public class CityStats implements Serializable {
    private String city;
    private Long complaintCount;

    public CityStats() {
    }

    public CityStats(String city, Long complaintCount) {
        this.city = city;
        this.complaintCount = complaintCount;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Long getComplaintCount() {
        return complaintCount;
    }

    public void setComplaintCount(Long complaintCount) {
        this.complaintCount = complaintCount;
    }

    @Override
    public String toString() {
        return "CityStats{city='" + city + "', complaintCount=" + complaintCount + "}";
    }
}
