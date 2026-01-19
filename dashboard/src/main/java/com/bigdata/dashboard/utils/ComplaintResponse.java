package com.bigdata.dashboard.utils;

import java.util.List;
import java.util.Map;

public class ComplaintResponse {
    private Map<String, Long> cityStats;
    private Map<String, Long> typeStats;
    private long totalComplaints;
    private List<Map<String, Object>> environmentalScores;

    public Map<String, Long> getCityStats() {
        return cityStats;
    }

    public void setCityStats(Map<String, Long> cityStats) {
        this.cityStats = cityStats;
    }

    public Map<String, Long> getTypeStats() {
        return typeStats;
    }

    public void setTypeStats(Map<String, Long> typeStats) {
        this.typeStats = typeStats;
    }

    public long getTotalComplaints() {
        return totalComplaints;
    }

    public void setTotalComplaints(long totalComplaints) {
        this.totalComplaints = totalComplaints;
    }

    public List<Map<String, Object>> getEnvironmentalScores() {
        return environmentalScores;
    }

    public void setEnvironmentalScores(List<Map<String, Object>> environmentalScores) {
        this.environmentalScores = environmentalScores;
    }
}
