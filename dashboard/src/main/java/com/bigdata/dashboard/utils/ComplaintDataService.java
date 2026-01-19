package com.bigdata.dashboard.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bigdata.dashboard.entity.CityStats;
import com.bigdata.dashboard.entity.TypeStats;
import com.bigdata.dashboard.entity.EnvironmentalScore;
import com.bigdata.dashboard.repository.CityStatsRepository;
import com.bigdata.dashboard.repository.TypeStatsRepository;
import com.bigdata.dashboard.repository.EnvironmentalScoreRepository;
import java.util.ArrayList;

/**
 * Service class to send complaint data messages to dashboard ui at fixed interval using
 * web-socket.
 */
@Service
public class ComplaintDataService {

    @Autowired
    private SimpMessagingTemplate template;

    @Autowired
    private CityStatsRepository cityStatsRepository;

    @Autowired
    private TypeStatsRepository typeStatsRepository;

    @Autowired
    private EnvironmentalScoreRepository environmentalScoreRepository;

    // Method sends data message every 10 seconds
    @Scheduled(fixedRate = 10000)
    public void trigger() {
        System.out.println("Complaint data triggered");
        
        Map<String, Long> cityStatsMap = new HashMap<>();
        Map<String, Long> typeStatsMap = new HashMap<>();
        long totalComplaints = 0;

        // Get city statistics
        List<CityStats> cityStatsList = cityStatsRepository.findAll();
        for (CityStats stats : cityStatsList) {
            cityStatsMap.put(stats.getCity(), stats.getComplaintCount());
            totalComplaints += stats.getComplaintCount();
        }

        // Get type statistics
        List<TypeStats> typeStatsList = typeStatsRepository.findAll();
        for (TypeStats stats : typeStatsList) {
            typeStatsMap.put(stats.getComplaintType(), stats.getComplaintCount());
        }

        // Get environmental scores
        List<EnvironmentalScore> environmentalScores = environmentalScoreRepository.findAll();
        List<Map<String, Object>> environmentalData = new ArrayList<>();
        for (EnvironmentalScore score : environmentalScores) {
            Map<String, Object> scoreData = new HashMap<>();
            scoreData.put("location", score.getLocation());
            scoreData.put("city", score.getCity());
            scoreData.put("score", score.getScore());
            scoreData.put("totalComplaints", score.getTotalComplaints());
            scoreData.put("highImpactCount", score.getHighImpactCount());
            scoreData.put("mediumImpactCount", score.getMediumImpactCount());
            scoreData.put("lowImpactCount", score.getLowImpactCount());
            scoreData.put("category", score.getCategory());
            scoreData.put("recommendation", score.getRecommendation());
            environmentalData.add(scoreData);
        }

        // Prepare response
        ComplaintResponse response = new ComplaintResponse();
        response.setCityStats(cityStatsMap);
        response.setTypeStats(typeStatsMap);
        response.setTotalComplaints(totalComplaints);
        response.setEnvironmentalScores(environmentalData);

        // Send to UI
        this.template.convertAndSend("/topic/complaints", response);
        
        System.out.println("Sent stats - Cities: " + cityStatsMap.size() + 
                         ", Types: " + typeStatsMap.size() + 
                         ", Total: " + totalComplaints);
    }
}
