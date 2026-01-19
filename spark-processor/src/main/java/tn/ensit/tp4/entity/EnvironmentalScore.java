package tn.ensit.tp4.entity;

import java.io.Serializable;

public class EnvironmentalScore implements Serializable {
    private String location;
    private String city;
    private Double score;
    private Long totalComplaints;
    private Long highImpactCount;
    private Long mediumImpactCount;
    private Long lowImpactCount;
    private String category;
    private String recommendation;

    public EnvironmentalScore() {}

    public EnvironmentalScore(String location, String city, Double score, Long totalComplaints,
                            Long highImpactCount, Long mediumImpactCount, Long lowImpactCount,
                            String category, String recommendation) {
        this.location = location;
        this.city = city;
        this.score = score;
        this.totalComplaints = totalComplaints;
        this.highImpactCount = highImpactCount;
        this.mediumImpactCount = mediumImpactCount;
        this.lowImpactCount = lowImpactCount;
        this.category = category;
        this.recommendation = recommendation;
    }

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
                ", totalComplaints=" + totalComplaints +
                ", category='" + category + '\'' +
                ", recommendation='" + recommendation + '\'' +
                '}';
    }
}
