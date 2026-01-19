package com.bigdata.dashboard.entity;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.io.Serializable;

@Table("environmental_score")
public class EnvironmentalScore implements Serializable {
    
    @PrimaryKeyColumn(name = "location", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private String location;

    @PrimaryKeyColumn(name = "city", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    private String city;

    @Column("score")
    private Double score;

    @Column("total_complaints")
    private Long totalComplaints;

    @Column("high_impact_count")
    private Long highImpactCount;

    @Column("medium_impact_count")
    private Long mediumImpactCount;

    @Column("low_impact_count")
    private Long lowImpactCount;

    @Column("category")
    private String category;

    @Column("recommendation")
    private String recommendation;

    // Getters and Setters
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public Long getTotalComplaints() { return totalComplaints; }
    public void setTotalComplaints(Long totalComplaints) { this.totalComplaints = totalComplaints; }

    public Long getHighImpactCount() { return highImpactCount; }
    public void setHighImpactCount(Long highImpactCount) { this.highImpactCount = highImpactCount; }

    public Long getMediumImpactCount() { return mediumImpactCount; }
    public void setMediumImpactCount(Long mediumImpactCount) { this.mediumImpactCount = mediumImpactCount; }

    public Long getLowImpactCount() { return lowImpactCount; }
    public void setLowImpactCount(Long lowImpactCount) { this.lowImpactCount = lowImpactCount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    @Override
    public String toString() {
        return "EnvironmentalScore{" +
                "location='" + location + '\'' +
                ", city='" + city + '\'' +
                ", score=" + score +
                ", category='" + category + '\'' +
                '}';
    }
}
