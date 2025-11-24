package com.emailinsights.analysis;

import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;
import software.amazon.awssdk.core.SdkBytes;
import com.emailinsights.model.EmailMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Extracts topics and themes from emails using AWS Bedrock (Claude).
 * 
 * Enables topic clustering and trend analysis by identifying:
 * - What customers are asking about
 * - Common issues or requests
 * - Feature requests
 * - Product areas mentioned
 * 
 * Topics are normalized for clustering (e.g., "billing_issue", "feature_request_mobile").
 */
public class TopicExtractor {
    
    private final BedrockRuntimeClient bedrockClient;
    private final ObjectMapper objectMapper;
    private static final String MODEL_ID = "anthropic.claude-3-haiku-20240307-v1:0";
    
    public TopicExtractor(BedrockRuntimeClient bedrockClient) {
        this.bedrockClient = bedrockClient;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Extract topics asynchronously
     */
    public CompletableFuture<List<String>> extractAsync(EmailMessage email) {
        return CompletableFuture.supplyAsync(() -> extract(email));
    }
    
    /**
     * Extract topics using Bedrock Claude model
     */
    public List<String> extract(EmailMessage email) {
        try {
            String prompt = buildExtractionPrompt(email);
            String response = invokeBedrock(prompt);
            return parseResponse(response);
            
        } catch (Exception e) {
            // Return empty list on error
            return new ArrayList<>();
        }
    }
    
    private String buildExtractionPrompt(EmailMessage email) {
        return String.format("""
            Extract the main topics and themes from this customer email.
            Focus on what the customer is asking about, requesting, or discussing.
            
            Email Subject: %s
            Email Body: %s
            
            Guidelines:
            - Identify 2-5 specific topics
            - Use snake_case format (e.g., "billing_dispute", "feature_request_mobile_app")
            - Be specific but general enough for clustering (avoid overly specific details)
            - Common topic categories include:
              * Technical issues: "login_issue", "performance_problem", "bug_report"
              * Billing: "billing_dispute", "refund_request", "subscription_cancel"
              * Features: "feature_request_mobile", "feature_request_api", "integration_request"
              * Support: "account_access", "password_reset", "data_export"
              * Feedback: "positive_feedback", "negative_feedback", "suggestion"
              * Delivery: "shipping_delay", "delivery_issue", "tracking_request"
            
            Respond ONLY with a JSON array of topic strings:
            ["topic1", "topic2", "topic3"]
            
            Example for an email about login problems on mobile:
            ["login_issue", "mobile_app", "technical_support"]
            """,
            email.getSubject() != null ? email.getSubject() : "No subject",
            email.getBody() != null ? truncateBody(email.getBody()) : "No body"
        );
    }
    
    private String invokeBedrock(String prompt) throws Exception {
        // Build request body for Claude
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("anthropic_version", "bedrock-2023-05-31");
        requestBody.put("max_tokens", 300);
        requestBody.put("temperature", 0);
        requestBody.put("messages", List.of(
            Map.of(
                "role", "user",
                "content", prompt
            )
        ));
        
        String requestBodyJson = objectMapper.writeValueAsString(requestBody);
        
        // Invoke Bedrock
        InvokeModelRequest request = InvokeModelRequest.builder()
            .modelId(MODEL_ID)
            .body(SdkBytes.fromUtf8String(requestBodyJson))
            .build();
        
        InvokeModelResponse response = bedrockClient.invokeModel(request);
        
        return response.body().asUtf8String();
    }
    
    private List<String> parseResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        
        // Extract the text content from Claude's response
        String contentText = root.get("content").get(0).get("text").asText();
        
        // Extract JSON array from the response
        int jsonStart = contentText.indexOf("[");
        int jsonEnd = contentText.lastIndexOf("]") + 1;
        
        if (jsonStart == -1 || jsonEnd <= jsonStart) {
            return new ArrayList<>();
        }
        
        String jsonContent = contentText.substring(jsonStart, jsonEnd);
        JsonNode topicsArray = objectMapper.readTree(jsonContent);
        
        // Parse topics
        List<String> topics = new ArrayList<>();
        if (topicsArray.isArray()) {
            for (JsonNode topicNode : topicsArray) {
                String topic = topicNode.asText().trim().toLowerCase();
                // Validate topic format and add
                if (isValidTopic(topic)) {
                    topics.add(topic);
                }
            }
        }
        
        // Ensure we have at least one topic
        if (topics.isEmpty()) {
            topics.add("general_inquiry");
        }
        
        return topics;
    }
    
    private boolean isValidTopic(String topic) {
        // Topics should be snake_case and reasonable length
        if (topic == null || topic.isEmpty() || topic.length() > 50) {
            return false;
        }
        
        // Should contain only lowercase letters, numbers, and underscores
        return topic.matches("^[a-z0-9_]+$");
    }
    
    private String truncateBody(String body) {
        // Limit body to 2000 chars to stay within token limits
        if (body.length() > 2000) {
            return body.substring(0, 2000) + "...";
        }
        return body;
    }
}
