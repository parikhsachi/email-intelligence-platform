package com.emailinsights.api;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST API for email analytics dashboard.
 * 
 * Provides endpoints for querying aggregated metrics:
 * - Sentiment trends over time
 * - Topic clusters and frequencies
 * - Response time analytics
 * - Volume metrics
 * 
 * This API layer separates the analytics from operational concerns,
 * demonstrating a different architectural approach from handler patterns.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow dashboard to connect
public class AnalyticsController {
    
    @Autowired
    private AnalyticsService analyticsService;
    
    /**
     * Get sentiment trends over a date range.
     * Returns daily sentiment scores for visualization.
     * 
     * Example: GET /api/sentiment/trends?startDate=2024-01-01&endDate=2024-01-31
     */
    @GetMapping("/sentiment/trends")
    public ResponseEntity<SentimentTrendsResponse> getSentimentTrends(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<SentimentDataPoint> trends = analyticsService.getSentimentTrends(startDate, endDate);
        
        SentimentTrendsResponse response = new SentimentTrendsResponse();
        response.setData(trends);
        response.setStartDate(startDate);
        response.setEndDate(endDate);
        response.setCount(trends.size());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get sentiment statistics for a date range.
     * Returns aggregated averages and percentiles.
     * 
     * Example: GET /api/sentiment/stats?startDate=2024-01-01&endDate=2024-01-31
     */
    @GetMapping("/sentiment/stats")
    public ResponseEntity<Map<String, Object>> getSentimentStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Map<String, Object> stats = analyticsService.getSentimentStats(startDate, endDate);
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Get top topics by message count.
     * Returns the most frequently mentioned topics.
     * 
     * Example: GET /api/topics/top?limit=10
     */
    @GetMapping("/topics/top")
    public ResponseEntity<TopTopicsResponse> getTopTopics(
            @RequestParam(defaultValue = "10") int limit) {
        
        List<TopicCluster> topics = analyticsService.getTopTopics(limit);
        
        TopTopicsResponse response = new TopTopicsResponse();
        response.setTopics(topics);
        response.setCount(topics.size());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get topic trends over time.
     * Shows how topic frequencies change.
     * 
     * Example: GET /api/topics/trends?topic=billing_issue&days=30
     */
    @GetMapping("/topics/trends")
    public ResponseEntity<TopicTrendResponse> getTopicTrend(
            @RequestParam String topic,
            @RequestParam(defaultValue = "30") int days) {
        
        TopicTrendResponse response = analyticsService.getTopicTrend(topic, days);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get email volume metrics.
     * Returns email counts by hour/day.
     * 
     * Example: GET /api/volume/daily?startDate=2024-01-01&endDate=2024-01-31
     */
    @GetMapping("/volume/daily")
    public ResponseEntity<VolumeMetricsResponse> getDailyVolume(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        VolumeMetricsResponse response = analyticsService.getDailyVolume(startDate, endDate);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get response time metrics.
     * Returns average, median, and percentiles for response times.
     * 
     * Example: GET /api/metrics/response-times?date=2024-01-15
     */
    @GetMapping("/metrics/response-times")
    public ResponseEntity<ResponseTimeMetrics> getResponseTimeMetrics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        ResponseTimeMetrics metrics = analyticsService.getResponseTimeMetrics(date);
        return ResponseEntity.ok(metrics);
    }
    
    /**
     * Get predictions for customer satisfaction.
     * Uses historical data to predict trends.
     * 
     * Example: GET /api/insights/predictions
     */
    @GetMapping("/insights/predictions")
    public ResponseEntity<PredictionsResponse> getPredictions() {
        
        PredictionsResponse predictions = analyticsService.generatePredictions();
        return ResponseEntity.ok(predictions);
    }
    
    /**
     * Get dashboard summary.
     * Returns key metrics for the dashboard overview.
     * 
     * Example: GET /api/dashboard/summary
     */
    @GetMapping("/dashboard/summary")
    public ResponseEntity<DashboardSummary> getDashboardSummary() {
        
        DashboardSummary summary = analyticsService.getDashboardSummary();
        return ResponseEntity.ok(summary);
    }
    
    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "email-intelligence-api",
            "version", "1.0.0"
        ));
    }
}
