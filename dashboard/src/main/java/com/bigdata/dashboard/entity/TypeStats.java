package com.bigdata.dashboard.entity;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.io.Serializable;

@Table("type_stats")
public class TypeStats implements Serializable {
    
    @PrimaryKeyColumn(name = "complainttype", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private String complaintType;

    @Column(value = "complaintcount")
    private Long complaintCount;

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
