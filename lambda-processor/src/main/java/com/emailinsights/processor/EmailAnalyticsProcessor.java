package com.emailinsights.processor;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.emailinsights.analysis.SentimentAnalyzer;
import com.emailinsights.analysis.TopicExtractor;
import com.emailinsights.aggregation.MetricsAggregator;
import com.emailinsights.model.EmailMessage;
import com.emailinsights.model.EmailAnalysis;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Event-driven email analytics processor.
 * Analyzes emails for insights and stores aggregated metrics.
 * 
 * Architecture: S3 Event → SQS → Lambda → Analysis → DynamoDB
 * 
 * This differs from operational patterns by focusing on analytics:
 * - Processes events asynchronously
 * - Stores time-series aggregates
 * - Enables trend analysis and predictions
 */
public class EmailAnalyticsProcessor implements RequestHandler<SQSEvent, Void> {
    
    private final S3Client s3Client;
    private final DynamoDbClient dynamoDbClient;
    private final BedrockRuntimeClient bedrockClient;
    private final SentimentAnalyzer sentimentAnalyzer;
    private final TopicExtractor topicExtractor;
    private final MetricsAggregator metricsAggregator;
    private final ObjectMapper objectMapper;
    
    public EmailAnalyticsProcessor() {
        this.s3Client = S3Client.builder().build();
        this.dynamoDbClient = DynamoDbClient.builder().build();
        this.bedrockClient = BedrockRuntimeClient.builder().build();
        this.sentimentAnalyzer = new SentimentAnalyzer(bedrockClient);
        this.topicExtractor = new TopicExtractor(bedrockClient);
        this.metricsAggregator = new MetricsAggregator(dynamoDbClient);
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public Void handleRequest(SQSEvent event, Context context) {
        context.getLogger().log("Processing " + event.getRecords().size() + " email events");
        
        // Process emails in parallel for better performance
        List<CompletableFuture<EmailAnalysis>> analysisFutures = event.getRecords().stream()
            .map(record -> CompletableFuture.supplyAsync(() -> processEmailEvent(record, context)))
            .collect(Collectors.toList());
        
        // Wait for all analyses to complete
        List<EmailAnalysis> analyses = analysisFutures.stream()
            .map(CompletableFuture::join)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        context.getLogger().log("Completed " + analyses.size() + " analyses");
        
        // Store individual analyses
        storeAnalyses(analyses, context);
        
        // Update aggregates for dashboard queries
        updateAggregates(analyses, context);
        
        return null;
    }
    
    private EmailAnalysis processEmailEvent(SQSEvent.SQSMessage message, Context context) {
        try {
            // Parse S3 event from SQS message
            Map<String, Object> s3Event = objectMapper.readValue(message.getBody(), Map.class);
            String bucket = extractBucket(s3Event);
            String key = extractKey(s3Event);
            
            context.getLogger().log("Processing email from s3://" + bucket + "/" + key);
            
            // Download email from S3
            EmailMessage email = downloadEmail(bucket, key);
            
            // Run parallel analysis with Bedrock
            CompletableFuture<Map<String, Double>> sentimentFuture = 
                sentimentAnalyzer.analyzeAsync(email);
            CompletableFuture<List<String>> topicsFuture = 
                topicExtractor.extractAsync(email);
            
            // Calculate basic metrics
            Map<String, Object> metrics = calculateMetrics(email);
            
            // Combine results
            EmailAnalysis analysis = new EmailAnalysis();
            analysis.setEmailId(email.getMessageId());
            analysis.setTimestamp(email.getTimestamp());
            analysis.setFrom(email.getFrom());
            analysis.setSubject(email.getSubject());
            analysis.setSentiment(sentimentFuture.join());
            analysis.setTopics(topicsFuture.join());
            analysis.setMetrics(metrics);
            
            return analysis;
            
        } catch (Exception e) {
            context.getLogger().log("Error processing email: " + e.getMessage());
            return null;
        }
    }
    
    private EmailMessage downloadEmail(String bucket, String key) {
        try {
            InputStream emailStream = s3Client.getObject(
                GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build()
            );
            
            // Parse email (simplified - in production would use JavaMail)
            byte[] emailBytes = emailStream.readAllBytes();
            String emailContent = new String(emailBytes);
            
            EmailMessage email = new EmailMessage();
            email.setMessageId(UUID.randomUUID().toString());
            email.setTimestamp(System.currentTimeMillis());
            email.setFrom(extractEmailHeader(emailContent, "From"));
            email.setSubject(extractEmailHeader(emailContent, "Subject"));
            email.setBody(extractEmailBody(emailContent));
            
            return email;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to download email", e);
        }
    }
    
    private Map<String, Object> calculateMetrics(EmailMessage email) {
        Map<String, Object> metrics = new HashMap<>();
        
        // Word count
        metrics.put("wordCount", email.getBody().split("\\s+").length);
        
        // Character count
        metrics.put("charCount", email.getBody().length());
        
        // Has attachments
        metrics.put("hasAttachments", false); // Would be parsed from email
        
        // Response time (if this is a reply)
        // Would need to track conversation threads
        metrics.put("hasResponseTime", false);
        
        return metrics;
    }
    
    private void storeAnalyses(List<EmailAnalysis> analyses, Context context) {
        context.getLogger().log("Storing " + analyses.size() + " analyses in DynamoDB");
        
        analyses.forEach(analysis -> {
            try {
                Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> item = 
                    toEmailEventItem(analysis);
                
                dynamoDbClient.putItem(builder -> builder
                    .tableName("EmailEvents")
                    .item(item)
                );
            } catch (Exception e) {
                context.getLogger().log("Error storing analysis: " + e.getMessage());
            }
        });
    }
    
    private void updateAggregates(List<EmailAnalysis> analyses, Context context) {
        context.getLogger().log("Updating aggregates for " + analyses.size() + " analyses");
        
        // Group by date for time-series aggregation
        Map<LocalDate, List<EmailAnalysis>> byDate = analyses.stream()
            .collect(Collectors.groupingBy(a -> 
                LocalDate.ofInstant(Instant.ofEpochMilli(a.getTimestamp()), ZoneOffset.UTC)
            ));
        
        // Update sentiment trends
        byDate.forEach((date, dayAnalyses) -> {
            double avgFrustration = dayAnalyses.stream()
                .mapToDouble(a -> a.getSentiment().getOrDefault("frustration", 0.0))
                .average()
                .orElse(0.0);
            
            double avgSatisfaction = dayAnalyses.stream()
                .mapToDouble(a -> a.getSentiment().getOrDefault("satisfaction", 0.0))
                .average()
                .orElse(0.0);
            
            metricsAggregator.updateSentimentTrend(date, avgFrustration, avgSatisfaction, dayAnalyses.size());
        });
        
        // Update topic clusters
        List<String> allTopics = analyses.stream()
            .flatMap(a -> a.getTopics().stream())
            .collect(Collectors.toList());
        
        metricsAggregator.updateTopicClusters(allTopics);
    }
    
    private Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> toEmailEventItem(
            EmailAnalysis analysis) {
        
        Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> item = new HashMap<>();
        
        item.put("EmailId", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder()
            .s(analysis.getEmailId()).build());
        item.put("Timestamp", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder()
            .n(String.valueOf(analysis.getTimestamp())).build());
        item.put("From", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder()
            .s(analysis.getFrom()).build());
        item.put("Subject", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder()
            .s(analysis.getSubject()).build());
        
        // Store sentiment as a map
        Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> sentimentMap = 
            new HashMap<>();
        analysis.getSentiment().forEach((key, value) -> 
            sentimentMap.put(key, software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder()
                .n(String.valueOf(value)).build())
        );
        item.put("Sentiment", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder()
            .m(sentimentMap).build());
        
        // Store topics as a list
        List<software.amazon.awssdk.services.dynamodb.model.AttributeValue> topicsList = 
            analysis.getTopics().stream()
                .map(topic -> software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder()
                    .s(topic).build())
                .collect(Collectors.toList());
        item.put("Topics", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder()
            .l(topicsList).build());
        
        return item;
    }
    
    private String extractBucket(Map<String, Object> s3Event) {
        // Simplified - would parse actual S3 event structure
        return "email-bucket";
    }
    
    private String extractKey(Map<String, Object> s3Event) {
        // Simplified - would parse actual S3 event structure
        return "emails/message.eml";
    }
    
    private String extractEmailHeader(String emailContent, String header) {
        // Simplified email parsing
        String[] lines = emailContent.split("\n");
        for (String line : lines) {
            if (line.startsWith(header + ":")) {
                return line.substring(header.length() + 1).trim();
            }
        }
        return "";
    }
    
    private String extractEmailBody(String emailContent) {
        // Simplified - would properly parse MIME messages
        int bodyStart = emailContent.indexOf("\n\n");
        if (bodyStart > 0) {
            return emailContent.substring(bodyStart).trim();
        }
        return emailContent;
    }
}
