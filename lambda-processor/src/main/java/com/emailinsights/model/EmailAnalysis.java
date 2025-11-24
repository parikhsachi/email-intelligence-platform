package com.emailinsights.model;

import java.util.List;
import java.util.Map;

/**
 * Represents the complete analysis of an email, including:
 * - Sentiment scores across multiple dimensions
 * - Extracted topics
 * - Basic metrics (word count, etc.)
 * 
 * This is the output of the analytics pipeline that gets stored in DynamoDB.
 */
public class EmailAnalysis {
    
    private String emailId;
    private long timestamp;
    private String from;
    private String subject;
    private Map<String, Double> sentiment;
    private List<String> topics;
    private Map<String, Object> metrics;
    
    public EmailAnalysis() {
    }
    
    // Getters and Setters
    
    public String getEmailId() {
        return emailId;
    }
    
    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getFrom() {
        return from;
    }
    
    public void setFrom(String from) {
        this.from = from;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public Map<String, Double> getSentiment() {
        return sentiment;
    }
    
    public void setSentiment(Map<String, Double> sentiment) {
        this.sentiment = sentiment;
    }
    
    public List<String> getTopics() {
        return topics;
    }
    
    public void setTopics(List<String> topics) {
        this.topics = topics;
    }
    
    public Map<String, Object> getMetrics() {
        return metrics;
    }
    
    public void setMetrics(Map<String, Object> metrics) {
        this.metrics = metrics;
    }
    
    @Override
    public String toString() {
        return "EmailAnalysis{" +
                "emailId='" + emailId + '\'' +
                ", timestamp=" + timestamp +
                ", from='" + from + '\'' +
                ", topicCount=" + (topics != null ? topics.size() : 0) +
                ", sentimentScores=" + (sentiment != null ? sentiment.size() : 0) +
                '}';
    }
}
