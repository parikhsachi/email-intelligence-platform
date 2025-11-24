package com.emailinsights.api;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Mock Analytics Service for testing and demos.
 * 
 * Generates realistic test data without requiring AWS infrastructure.
 * Activate with spring.profiles.active=mock
 */
@Service
@Profile("mock")
public class MockAnalyticsService extends AnalyticsService {
    
    private static final Random random = new Random(42); // Fixed seed for consistency
    
    public MockAnalyticsService() {
        super(null); // No DynamoDB client needed for mock
    }
    
    @Override
    public List<SentimentDataPoint> getSentimentTrends(LocalDate startDate, LocalDate endDate) {
        List<SentimentDataPoint> trends = new ArrayList<>();
        
        LocalDate current = startDate;
        double satisfaction = 0.65; // Start at 65%
        double frustration = 0.25; // Start at 25%
        
        while (!current.isAfter(endDate)) {
            SentimentDataPoint point = new SentimentDataPoint();
            point.setDate(current);
            
            // Add some realistic variation
            satisfaction += (random.nextDouble() - 0.5) * 0.1;
            satisfaction = Math.max(0.4, Math.min(0.9, satisfaction)); // Keep in range
            
            frustration += (random.nextDouble() - 0.5) * 0.08;
            frustration = Math.max(0.1, Math.min(0.5, frustration));
            
            point.setAvgSatisfaction(satisfaction);
            point.setAvgFrustration(frustration);
            point.setEmailCount(80 + random.nextInt(40)); // 80-120 emails per day
            point.setOverallScore((satisfaction * 0.7) + ((1.0 - frustration) * 0.3));
            
            trends.add(point);
            current = current.plusDays(1);
        }
        
        return trends;
    }
    
    @Override
    public Map<String, Object> getSentimentStats(LocalDate startDate, LocalDate endDate) {
        List<SentimentDataPoint> trends = getSentimentTrends(startDate, endDate);
        
        double avgFrustration = trends.stream()
            .mapToDouble(SentimentDataPoint::getAvgFrustration)
            .average()
            .orElse(0.25);
        
        double avgSatisfaction = trends.stream()
            .mapToDouble(SentimentDataPoint::getAvgSatisfaction)
            .average()
            .orElse(0.65);
        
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
    
    @Override
    public List<TopicCluster> getTopTopics(int limit) {
        List<TopicCluster> topics = Arrays.asList(
            createTopic("billing_issue", 245),
            createTopic("technical_support", 189),
            createTopic("feature_request_mobile", 156),
            createTopic("account_access", 142),
            createTopic("delivery_delay", 128),
            createTopic("password_reset", 98),
            createTopic("refund_request", 87),
            createTopic("product_inquiry", 76),
            createTopic("bug_report", 65),
            createTopic("positive_feedback", 54),
            createTopic("integration_request", 43),
            createTopic("data_export", 38),
            createTopic("subscription_cancel", 32),
            createTopic("performance_issue", 28),
            createTopic("api_documentation", 21)
        );
        
        return topics.stream()
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    @Override
    public TopicTrendResponse getTopicTrend(String topic, int days) {
        TopicTrendResponse response = new TopicTrendResponse();
        response.setTopic(topic);
        response.setDays(days);
        
        // Simulate trends
        long currentCount = 50 + random.nextInt(200);
        response.setCurrentCount(currentCount);
        
        if (random.nextDouble() > 0.5) {
            response.setTrend("increasing");
        } else if (random.nextDouble() > 0.3) {
            response.setTrend("stable");
        } else {
            response.setTrend("decreasing");
        }
        
        return response;
    }
    
    @Override
    public VolumeMetricsResponse getDailyVolume(LocalDate startDate, LocalDate endDate) {
        VolumeMetricsResponse response = new VolumeMetricsResponse();
        response.setStartDate(startDate);
        response.setEndDate(endDate);
        
        List<VolumeDataPoint> volumeData = new ArrayList<>();
        LocalDate current = startDate;
        int totalEmails = 0;
        
        while (!current.isAfter(endDate)) {
            VolumeDataPoint point = new VolumeDataPoint();
            point.setDate(current);
            
            // Simulate weekly patterns (lower on weekends)
            int dayOfWeek = current.getDayOfWeek().getValue();
            int baseCount = dayOfWeek < 6 ? 100 : 60; // Weekday vs weekend
            int count = baseCount + random.nextInt(30) - 15;
            
            point.setCount(count);
            volumeData.add(point);
            totalEmails += count;
            
            current = current.plusDays(1);
        }
        
        response.setData(volumeData);
        response.setTotalEmails(totalEmails);
        
        return response;
    }
    
    @Override
    public ResponseTimeMetrics getResponseTimeMetrics(LocalDate date) {
        ResponseTimeMetrics metrics = new ResponseTimeMetrics();
        metrics.setDate(date);
        
        // Simulate response time metrics (in milliseconds)
        metrics.setAverage(3600000.0 + random.nextDouble() * 1800000.0); // 1-2.5 hours
        metrics.setMedian(2700000.0 + random.nextDouble() * 900000.0); // 45-60 min
        metrics.setP95(7200000.0 + random.nextDouble() * 1800000.0); // 2-2.5 hours
        metrics.setP99(10800000.0 + random.nextDouble() * 3600000.0); // 3-4 hours
        metrics.setCount(85 + random.nextInt(30));
        
        return metrics;
    }
    
    @Override
    public PredictionsResponse generatePredictions() {
        PredictionsResponse predictions = new PredictionsResponse();
        predictions.setBasedOnDays(30);
        
        // Simulate improving trend
        predictions.setPredictedSatisfactionTrend("improving");
        predictions.setConfidence(0.78);
        
        return predictions;
    }
    
    @Override
    public DashboardSummary getDashboardSummary() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);
        
        Map<String, Object> sentimentStats = getSentimentStats(startDate, endDate);
        List<TopicCluster> topTopics = getTopTopics(5);
        
        DashboardSummary summary = new DashboardSummary();
        summary.setAvgSatisfaction((Double) sentimentStats.get("avgSatisfaction"));
        summary.setAvgFrustration((Double) sentimentStats.get("avgFrustration"));
        summary.setTotalEmails((Integer) sentimentStats.get("totalEmails"));
        summary.setTopTopics(topTopics);
        summary.setPeriod("Last 7 days");
        
        return summary;
    }
    
    // Helper methods
    
    private TopicCluster createTopic(String name, long count) {
        TopicCluster cluster = new TopicCluster();
        cluster.setTopic(name);
        cluster.setCount(count);
        cluster.setLastSeen(System.currentTimeMillis() - random.nextInt(86400000)); // Within last day
        return cluster;
    }
}
