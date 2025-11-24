package com.emailinsights.api;

import java.time.LocalDate;

public class SentimentDataPoint {
    private LocalDate date;
    private double avgFrustration;
    private double avgSatisfaction;
    private int emailCount;
    private double overallScore;
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public double getAvgFrustration() {
        return avgFrustration;
    }
    
    public void setAvgFrustration(double avgFrustration) {
        this.avgFrustration = avgFrustration;
    }
    
    public double getAvgSatisfaction() {
        return avgSatisfaction;
    }
    
    public void setAvgSatisfaction(double avgSatisfaction) {
        this.avgSatisfaction = avgSatisfaction;
    }
    
    public int getEmailCount() {
        return emailCount;
    }
    
    public void setEmailCount(int emailCount) {
        this.emailCount = emailCount;
    }
    
    public double getOverallScore() {
        return overallScore;
    }
    
    public void setOverallScore(double overallScore) {
        this.overallScore = overallScore;
    }
}

class SentimentTrendsResponse {
    private List<SentimentDataPoint> data;
    private LocalDate startDate;
    private LocalDate endDate;
    private int count;
    
    public List<SentimentDataPoint> getData() {
        return data;
    }
    
    public void setData(List<SentimentDataPoint> data) {
        this.data = data;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public int getCount() {
        return count;
    }
    
    public void setCount(int count) {
        this.count = count;
    }
}

class TopicCluster {
    private String topic;
    private long count;
    private long lastSeen;
    
    public String getTopic() {
        return topic;
    }
    
    public void setTopic(String topic) {
        this.topic = topic;
    }
    
    public long getCount() {
        return count;
    }
    
    public void setCount(long count) {
        this.count = count;
    }
    
    public long getLastSeen() {
        return lastSeen;
    }
    
    public void setLastSeen(long lastSeen) {
        this.lastSeen = lastSeen;
    }
}

class TopTopicsResponse {
    private List<TopicCluster> topics;
    private int count;
    
    public List<TopicCluster> getTopics() {
        return topics;
    }
    
    public void setTopics(List<TopicCluster> topics) {
        this.topics = topics;
    }
    
    public int getCount() {
        return count;
    }
    
    public void setCount(int count) {
        this.count = count;
    }
}

class TopicTrendResponse {
    private String topic;
    private int days;
    private String trend;
    private long currentCount;
    
    public String getTopic() {
        return topic;
    }
    
    public void setTopic(String topic) {
        this.topic = topic;
    }
    
    public int getDays() {
        return days;
    }
    
    public void setDays(int days) {
        this.days = days;
    }
    
    public String getTrend() {
        return trend;
    }
    
    public void setTrend(String trend) {
        this.trend = trend;
    }
    
    public long getCurrentCount() {
        return currentCount;
    }
    
    public void setCurrentCount(long currentCount) {
        this.currentCount = currentCount;
    }
}

class VolumeDataPoint {
    private LocalDate date;
    private int count;
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public int getCount() {
        return count;
    }
    
    public void setCount(int count) {
        this.count = count;
    }
}

class VolumeMetricsResponse {
    private LocalDate startDate;
    private LocalDate endDate;
    private List<VolumeDataPoint> data;
    private int totalEmails;
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public List<VolumeDataPoint> getData() {
        return data;
    }
    
    public void setData(List<VolumeDataPoint> data) {
        this.data = data;
    }
    
    public int getTotalEmails() {
        return totalEmails;
    }
    
    public void setTotalEmails(int totalEmails) {
        this.totalEmails = totalEmails;
    }
}

class ResponseTimeMetrics {
    private LocalDate date;
    private double average;
    private double median;
    private double p95;
    private double p99;
    private int count;
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public double getAverage() {
        return average;
    }
    
    public void setAverage(double average) {
        this.average = average;
    }
    
    public double getMedian() {
        return median;
    }
    
    public void setMedian(double median) {
        this.median = median;
    }
    
    public double getP95() {
        return p95;
    }
    
    public void setP95(double p95) {
        this.p95 = p95;
    }
    
    public double getP99() {
        return p99;
    }
    
    public void setP99(double p99) {
        this.p99 = p99;
    }
    
    public int getCount() {
        return count;
    }
    
    public void setCount(int count) {
        this.count = count;
    }
}

class PredictionsResponse {
    private String predictedSatisfactionTrend;
    private double confidence;
    private int basedOnDays;
    
    public String getPredictedSatisfactionTrend() {
        return predictedSatisfactionTrend;
    }
    
    public void setPredictedSatisfactionTrend(String predictedSatisfactionTrend) {
        this.predictedSatisfactionTrend = predictedSatisfactionTrend;
    }
    
    public double getConfidence() {
        return confidence;
    }
    
    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }
    
    public int getBasedOnDays() {
        return basedOnDays;
    }
    
    public void setBasedOnDays(int basedOnDays) {
        this.basedOnDays = basedOnDays;
    }
}

class DashboardSummary {
    private double avgSatisfaction;
    private double avgFrustration;
    private int totalEmails;
    private List<TopicCluster> topTopics;
    private String period;
    
    public double getAvgSatisfaction() {
        return avgSatisfaction;
    }
    
    public void setAvgSatisfaction(double avgSatisfaction) {
        this.avgSatisfaction = avgSatisfaction;
    }
    
    public double getAvgFrustration() {
        return avgFrustration;
    }
    
    public void setAvgFrustration(double avgFrustration) {
        this.avgFrustration = avgFrustration;
    }
    
    public int getTotalEmails() {
        return totalEmails;
    }
    
    public void setTotalEmails(int totalEmails) {
        this.totalEmails = totalEmails;
    }
    
    public List<TopicCluster> getTopTopics() {
        return topTopics;
    }
    
    public void setTopTopics(List<TopicCluster> topTopics) {
        this.topTopics = topTopics;
    }
    
    public String getPeriod() {
        return period;
    }
    
    public void setPeriod(String period) {
        this.period = period;
    }
}
