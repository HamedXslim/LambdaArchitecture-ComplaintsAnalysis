package tn.ensit.tp4.entity;

import java.io.Serializable;

public class TypeStats implements Serializable {
    private String complaintType;
    private Long complaintCount;

    public TypeStats() {
    }

    public TypeStats(String complaintType, Long complaintCount) {
        this.complaintType = complaintType;
        this.complaintCount = complaintCount;
    }

    public String getComplaintType() {
        return complaintType;
    }

    public void setComplaintType(String complaintType) {
        this.complaintType = complaintType;
    }

    public Long getComplaintCount() {
        return complaintCount;
    }

    public void setComplaintCount(Long complaintCount) {
        this.complaintCount = complaintCount;
    }

    @Override
    public String toString() {
        return "TypeStats{complaintType='" + complaintType + "', complaintCount=" + complaintCount + "}";
    }
}
