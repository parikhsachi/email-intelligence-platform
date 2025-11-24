package com.emailinsights.api;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for email analytics.
 * 
 * Queries DynamoDB aggregates and provides business logic
 * for dashboard visualizations and insights.
 */
@Service
public class AnalyticsService {
    
    private final DynamoDbClient dynamoDbClient;
    
    public AnalyticsService(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
    }
    
    /**
     * Get sentiment trends for a date range
     */
    public List<SentimentDataPoint> getSentimentTrends(LocalDate startDate, LocalDate endDate) {
        try {
            QueryRequest request = QueryRequest.builder()
                .tableName("SentimentAggregates")
                .keyConditionExpression("MetricType = :type AND DateKey BETWEEN :start AND :end")
                .expressionAttributeValues(Map.of(
                    ":type", AttributeValue.builder().s("SENTIMENT").build(),
                    ":start", AttributeValue.builder().s(startDate.toString()).build(),
                    ":end", AttributeValue.builder().s(endDate.toString()).build()
                ))
                .build();
            
            QueryResponse response = dynamoDbClient.query(request);
            
            return response.items().stream()
                .map(this::toSentimentDataPoint)
                .sorted(Comparator.comparing(SentimentDataPoint::getDate))
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            System.err.println("Error getting sentiment trends: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Get aggregated sentiment statistics
     */
    public Map<String, Object> getSentimentStats(LocalDate startDate, LocalDate endDate) {
        List<SentimentDataPoint> trends = getSentimentTrends(startDate, endDate);
        
        if (trends.isEmpty()) {
            return getDefaultSentimentStats();
        }
        
        double avgFrustration = trends.stream()
            .mapToDouble(SentimentDataPoint::getAvgFrustration)
            .average()
            .orElse(0.0);
        
        double avgSatisfaction = trends.stream()
            .mapToDouble(SentimentDataPoint::getAvgSatisfaction)
            .average()
            .orElse(0.5);
        
        int totalEmails = trends.stream()
            .mapToInt(SentimentDataPoint::getEmailCount)
            .sum();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("avgFrustration", avgFrustration);
        stats.put("avgSatisfaction", avgSatisfaction);
        stats.put("totalEmails", totalEmails);
        stats.put("daysAnalyzed", trends.size());
        stats.put("overallScore", (avgSatisfaction * 0.7) + ((1.0 - avgFrustration) * 0.3));
        
        return stats;
    }
    
    /**
     * Get top topics by message count
     */
    public List<TopicCluster> getTopTopics(int limit) {
        try {
            ScanRequest request = ScanRequest.builder()
                .tableName("TopicClusters")
                .limit(100)
                .build();
            
            ScanResponse response = dynamoDbClient.scan(request);
            
            return response.items().stream()
                .map(this::toTopicCluster)
                .sorted(Comparator.comparing(TopicCluster::getCount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            System.err.println("Error getting top topics: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Get topic trend over time
     */
    public TopicTrendResponse getTopicTrend(String topic, int days) {
        // This would query historical data for a specific topic
        // For now, return a simplified response
        TopicTrendResponse response = new TopicTrendResponse();
        response.setTopic(topic);
        response.setDays(days);
        response.setTrend("stable");
        response.setCurrentCount(0L);
        
        return response;
    }
    
    /**
     * Get daily email volume
     */
    public VolumeMetricsResponse getDailyVolume(LocalDate startDate, LocalDate endDate) {
        // Query sentiment aggregates for email counts
        List<SentimentDataPoint> trends = getSentimentTrends(startDate, endDate);
        
        VolumeMetricsResponse response = new VolumeMetricsResponse();
        response.setStartDate(startDate);
        response.setEndDate(endDate);
        
        List<VolumeDataPoint> volumeData = trends.stream()
            .map(t -> {
                VolumeDataPoint vdp = new VolumeDataPoint();
                vdp.setDate(t.getDate());
                vdp.setCount(t.getEmailCount());
                return vdp;
            })
            .collect(Collectors.toList());
        
        response.setData(volumeData);
        response.setTotalEmails(volumeData.stream().mapToInt(VolumeDataPoint::getCount).sum());
        
        return response;
    }
    
    /**
     * Get response time metrics
     */
    public ResponseTimeMetrics getResponseTimeMetrics(LocalDate date) {
        try {
            // Query response metrics for the date
            // Simplified implementation
            ResponseTimeMetrics metrics = new ResponseTimeMetrics();
            metrics.setDate(date);
            metrics.setAverage(0.0);
            metrics.setMedian(0.0);
            metrics.setP95(0.0);
            metrics.setP99(0.0);
            metrics.setCount(0);
            
            return metrics;
            
        } catch (Exception e) {
            System.err.println("Error getting response time metrics: " + e.getMessage());
            return new ResponseTimeMetrics();
        }
    }
    
    /**
     * Generate predictions based on historical data
     */
    public PredictionsResponse generatePredictions() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        
        List<SentimentDataPoint> recentTrends = getSentimentTrends(startDate, endDate);
        
        PredictionsResponse predictions = new PredictionsResponse();
        predictions.setBasedOnDays(30);
        
        if (recentTrends.size() < 7) {
            predictions.setPredictedSatisfactionTrend("insufficient_data");
            predictions.setConfidence(0.0);
            return predictions;
        }
        
        // Simple trend calculation (first half vs second half)
        int midpoint = recentTrends.size() / 2;
        double firstHalfAvg = recentTrends.subList(0, midpoint).stream()
            .mapToDouble(SentimentDataPoint::getAvgSatisfaction)
            .average()
            .orElse(0.5);
        
        double secondHalfAvg = recentTrends.subList(midpoint, recentTrends.size()).stream()
            .mapToDouble(SentimentDataPoint::getAvgSatisfaction)
            .average()
            .orElse(0.5);
        
        double trend = secondHalfAvg - firstHalfAvg;
        
        if (trend > 0.05) {
            predictions.setPredictedSatisfactionTrend("improving");
        } else if (trend < -0.05) {
            predictions.setPredictedSatisfactionTrend("declining");
        } else {
            predictions.setPredictedSatisfactionTrend("stable");
        }
        
        predictions.setConfidence(Math.min(Math.abs(trend) * 5, 1.0));
        
        return predictions;
    }
    
    /**
     * Get dashboard summary with key metrics
     */
    public DashboardSummary getDashboardSummary() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);
        
        Map<String, Object> sentimentStats = getSentimentStats(startDate, endDate);
        List<TopicCluster> topTopics = getTopTopics(5);
        
        DashboardSummary summary = new DashboardSummary();
        summary.setAvgSatisfaction((Double) sentimentStats.getOrDefault("avgSatisfaction", 0.5));
        summary.setAvgFrustration((Double) sentimentStats.getOrDefault("avgFrustration", 0.0));
        summary.setTotalEmails((Integer) sentimentStats.getOrDefault("totalEmails", 0));
        summary.setTopTopics(topTopics);
        summary.setPeriod("Last 7 days");
        
        return summary;
    }
    
    // Helper methods
    
    private SentimentDataPoint toSentimentDataPoint(Map<String, AttributeValue> item) {
        SentimentDataPoint point = new SentimentDataPoint();
        point.setDate(LocalDate.parse(item.get("DateKey").s()));
        point.setAvgFrustration(Double.parseDouble(item.get("AvgFrustration").n()));
        point.setAvgSatisfaction(Double.parseDouble(item.get("AvgSatisfaction").n()));
        point.setEmailCount(Integer.parseInt(item.get("EmailCount").n()));
        
        if (item.containsKey("OverallScore")) {
            point.setOverallScore(Double.parseDouble(item.get("OverallScore").n()));
        }
        
        return point;
    }
    
    private TopicCluster toTopicCluster(Map<String, AttributeValue> item) {
        TopicCluster cluster = new TopicCluster();
        cluster.setTopic(item.get("Topic").s());
        cluster.setCount(Long.parseLong(item.get("MessageCount").n()));
        
        if (item.containsKey("LastSeen")) {
            cluster.setLastSeen(Long.parseLong(item.get("LastSeen").n()));
        }
        
        return cluster;
    }
    
    private Map<String, Object> getDefaultSentimentStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("avgFrustration", 0.0);
        stats.put("avgSatisfaction", 0.5);
        stats.put("totalEmails", 0);
        stats.put("daysAnalyzed", 0);
        stats.put("overallScore", 0.5);
        return stats;
    }
}
