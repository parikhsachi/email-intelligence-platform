package com.emailinsights.aggregation;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Aggregates email analytics into time-series metrics for dashboard queries.
 * 
 * Maintains three types of aggregates in DynamoDB:
 * 1. SentimentAggregates - Daily sentiment trends
 * 2. TopicClusters - Topic frequency tracking
 * 3. ResponseMetrics - Response time distributions
 * 
 * This enables efficient querying for dashboard visualizations without
 * scanning all individual email events.
 */
public class MetricsAggregator {
    
    private final DynamoDbClient dynamoDbClient;
    
    public MetricsAggregator(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
    }
    
    /**
     * Update sentiment trend aggregates for a specific date.
     * Stores daily averages for dashboard trend charts.
     */
    public void updateSentimentTrend(LocalDate date, double avgFrustration, 
                                    double avgSatisfaction, int emailCount) {
        try {
            String dateKey = date.toString(); // e.g., "2024-01-15"
            
            Map<String, AttributeValue> item = new HashMap<>();
            item.put("DateKey", AttributeValue.builder().s(dateKey).build());
            item.put("MetricType", AttributeValue.builder().s("SENTIMENT").build());
            item.put("AvgFrustration", AttributeValue.builder().n(String.valueOf(avgFrustration)).build());
            item.put("AvgSatisfaction", AttributeValue.builder().n(String.valueOf(avgSatisfaction)).build());
            item.put("EmailCount", AttributeValue.builder().n(String.valueOf(emailCount)).build());
            item.put("Timestamp", AttributeValue.builder().n(String.valueOf(System.currentTimeMillis())).build());
            
            // Calculate overall sentiment score
            double overallScore = (avgSatisfaction * 0.7) + ((1.0 - avgFrustration) * 0.3);
            item.put("OverallScore", AttributeValue.builder().n(String.valueOf(overallScore)).build());
            
            dynamoDbClient.putItem(PutItemRequest.builder()
                .tableName("SentimentAggregates")
                .item(item)
                .build());
                
        } catch (Exception e) {
            System.err.println("Error updating sentiment trend: " + e.getMessage());
        }
    }
    
    /**
     * Update topic cluster counts.
     * Increments message counts for each topic to track popularity.
     */
    public void updateTopicClusters(List<String> topics) {
        if (topics == null || topics.isEmpty()) {
            return;
        }
        
        // Count topic frequencies in this batch
        Map<String, Long> topicCounts = topics.stream()
            .collect(Collectors.groupingBy(
                topic -> topic,
                Collectors.counting()
            ));
        
        // Update each topic's count in DynamoDB
        topicCounts.forEach((topic, count) -> {
            try {
                UpdateItemRequest request = UpdateItemRequest.builder()
                    .tableName("TopicClusters")
                    .key(Map.of("Topic", AttributeValue.builder().s(topic).build()))
                    .updateExpression("ADD MessageCount :count SET LastSeen = :timestamp, #n = if_not_exists(#n, :topic)")
                    .expressionAttributeNames(Map.of("#n", "TopicName"))
                    .expressionAttributeValues(Map.of(
                        ":count", AttributeValue.builder().n(String.valueOf(count)).build(),
                        ":timestamp", AttributeValue.builder().n(String.valueOf(System.currentTimeMillis())).build(),
                        ":topic", AttributeValue.builder().s(topic).build()
                    ))
                    .build();
                
                dynamoDbClient.updateItem(request);
                
            } catch (Exception e) {
                System.err.println("Error updating topic cluster for " + topic + ": " + e.getMessage());
            }
        });
    }
    
    /**
     * Update response time metrics (for emails that are replies).
     * Stores response times bucketed by hour for trend analysis.
     */
    public void updateResponseMetrics(String emailId, long responseTimeMs, long timestamp) {
        try {
            String hourBucket = getHourBucket(timestamp);
            
            Map<String, AttributeValue> item = new HashMap<>();
            item.put("HourBucket", AttributeValue.builder().s(hourBucket).build());
            item.put("EmailId", AttributeValue.builder().s(emailId).build());
            item.put("ResponseTimeMs", AttributeValue.builder().n(String.valueOf(responseTimeMs)).build());
            item.put("Timestamp", AttributeValue.builder().n(String.valueOf(timestamp)).build());
            
            dynamoDbClient.putItem(PutItemRequest.builder()
                .tableName("ResponseMetrics")
                .item(item)
                .build());
                
        } catch (Exception e) {
            System.err.println("Error updating response metrics: " + e.getMessage());
        }
    }
    
    /**
     * Update hourly email volume metrics.
     * Tracks how many emails are received per hour.
     */
    public void updateVolumeMetrics(LocalDate date, int hour, int emailCount) {
        try {
            String hourKey = date.toString() + "T" + String.format("%02d", hour);
            
            UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName("VolumeMetrics")
                .key(Map.of("HourKey", AttributeValue.builder().s(hourKey).build()))
                .updateExpression("ADD EmailCount :count SET #d = :date, #h = :hour, LastUpdated = :timestamp")
                .expressionAttributeNames(Map.of(
                    "#d", "Date",
                    "#h", "Hour"
                ))
                .expressionAttributeValues(Map.of(
                    ":count", AttributeValue.builder().n(String.valueOf(emailCount)).build(),
                    ":date", AttributeValue.builder().s(date.toString()).build(),
                    ":hour", AttributeValue.builder().n(String.valueOf(hour)).build(),
                    ":timestamp", AttributeValue.builder().n(String.valueOf(System.currentTimeMillis())).build()
                ))
                .build();
            
            dynamoDbClient.updateItem(request);
            
        } catch (Exception e) {
            System.err.println("Error updating volume metrics: " + e.getMessage());
        }
    }
    
    /**
     * Get sentiment statistics for a date range.
     * Useful for calculating trends and predictions.
     */
    public Map<String, Double> getSentimentStats(LocalDate startDate, LocalDate endDate) {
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
            
            if (response.items().isEmpty()) {
                return getDefaultStats();
            }
            
            // Calculate averages across date range
            double totalFrustration = 0;
            double totalSatisfaction = 0;
            int count = 0;
            
            for (Map<String, AttributeValue> item : response.items()) {
                totalFrustration += Double.parseDouble(item.get("AvgFrustration").n());
                totalSatisfaction += Double.parseDouble(item.get("AvgSatisfaction").n());
                count++;
            }
            
            Map<String, Double> stats = new HashMap<>();
            stats.put("avgFrustration", totalFrustration / count);
            stats.put("avgSatisfaction", totalSatisfaction / count);
            stats.put("daysAnalyzed", (double) count);
            
            return stats;
            
        } catch (Exception e) {
            System.err.println("Error getting sentiment stats: " + e.getMessage());
            return getDefaultStats();
        }
    }
    
    /**
     * Get top N topics by message count
     */
    public List<Map<String, Object>> getTopTopics(int limit) {
        try {
            ScanRequest request = ScanRequest.builder()
                .tableName("TopicClusters")
                .limit(100) // Get more than needed for sorting
                .build();
            
            ScanResponse response = dynamoDbClient.scan(request);
            
            return response.items().stream()
                .map(item -> {
                    Map<String, Object> topic = new HashMap<>();
                    topic.put("topic", item.get("Topic").s());
                    topic.put("count", Long.parseLong(item.get("MessageCount").n()));
                    return topic;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("count"), (Long) a.get("count")))
                .limit(limit)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            System.err.println("Error getting top topics: " + e.getMessage());
            return List.of();
        }
    }
    
    private String getHourBucket(long timestampMs) {
        // Bucket by hour for aggregation
        // e.g., "2024-01-15T14:00:00Z"
        return java.time.Instant.ofEpochMilli(timestampMs)
            .truncatedTo(java.time.temporal.ChronoUnit.HOURS)
            .toString();
    }
    
    private Map<String, Double> getDefaultStats() {
        Map<String, Double> stats = new HashMap<>();
        stats.put("avgFrustration", 0.0);
        stats.put("avgSatisfaction", 0.5);
        stats.put("daysAnalyzed", 0.0);
        return stats;
    }
}
