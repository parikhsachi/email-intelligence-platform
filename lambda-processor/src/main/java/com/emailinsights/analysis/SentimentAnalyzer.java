package com.emailinsights.analysis;

import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;
import software.amazon.awssdk.core.SdkBytes;
import com.emailinsights.model.EmailMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Analyzes email sentiment using AWS Bedrock (Claude).
 * 
 * Returns granular sentiment scores across multiple dimensions:
 * - Frustration level (0.0-1.0)
 * - Satisfaction level (0.0-1.0)
 * - Urgency level (0.0-1.0)
 * - Confusion level (0.0-1.0)
 * - Politeness level (0.0-1.0)
 * 
 * This provides richer insights than simple positive/negative classification.
 */
public class SentimentAnalyzer {
    
    private final BedrockRuntimeClient bedrockClient;
    private final ObjectMapper objectMapper;
    private static final String MODEL_ID = "anthropic.claude-3-haiku-20240307-v1:0";
    
    public SentimentAnalyzer(BedrockRuntimeClient bedrockClient) {
        this.bedrockClient = bedrockClient;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Analyze sentiment asynchronously
     */
    public CompletableFuture<Map<String, Double>> analyzeAsync(EmailMessage email) {
        return CompletableFuture.supplyAsync(() -> analyze(email));
    }
    
    /**
     * Analyze sentiment using Bedrock Claude model
     */
    public Map<String, Double> analyze(EmailMessage email) {
        try {
            String prompt = buildAnalysisPrompt(email);
            String response = invokeBedrock(prompt);
            return parseResponse(response);
            
        } catch (Exception e) {
            // Return neutral scores on error
            return getDefaultScores();
        }
    }
    
    private String buildAnalysisPrompt(EmailMessage email) {
        return String.format("""
            Analyze the sentiment of this customer email across multiple dimensions.
            
            Email Subject: %s
            Email Body: %s
            
            Provide sentiment scores from 0.0 to 1.0 for each dimension:
            
            1. frustration: How frustrated or upset is the sender? (0.0 = calm, 1.0 = very frustrated)
            2. satisfaction: How satisfied are they with the service/product? (0.0 = dissatisfied, 1.0 = very satisfied)
            3. urgency: How urgent is their request or issue? (0.0 = not urgent, 1.0 = extremely urgent)
            4. confusion: How confused or unclear are they? (0.0 = clear understanding, 1.0 = very confused)
            5. politeness: How polite is their tone? (0.0 = rude, 1.0 = very polite)
            
            Also provide:
            - primary_emotion: The main emotion (happy/frustrated/neutral/confused/angry/concerned)
            - intensity: Overall emotional intensity (low/medium/high)
            
            Respond ONLY with valid JSON in this exact format:
            {
              "frustration": 0.0,
              "satisfaction": 0.0,
              "urgency": 0.0,
              "confusion": 0.0,
              "politeness": 0.0,
              "primary_emotion": "neutral",
              "intensity": "low"
            }
            """,
            email.getSubject() != null ? email.getSubject() : "No subject",
            email.getBody() != null ? truncateBody(email.getBody()) : "No body"
        );
    }
    
    private String invokeBedrock(String prompt) throws Exception {
        // Build request body for Claude
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("anthropic_version", "bedrock-2023-05-31");
        requestBody.put("max_tokens", 500);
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
    
    private Map<String, Double> parseResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        
        // Extract the text content from Claude's response
        String contentText = root.get("content").get(0).get("text").asText();
        
        // Extract JSON from the response (Claude might add explanation text)
        int jsonStart = contentText.indexOf("{");
        int jsonEnd = contentText.lastIndexOf("}") + 1;
        
        if (jsonStart == -1 || jsonEnd <= jsonStart) {
            return getDefaultScores();
        }
        
        String jsonContent = contentText.substring(jsonStart, jsonEnd);
        JsonNode analysisNode = objectMapper.readTree(jsonContent);
        
        // Parse sentiment scores
        Map<String, Double> scores = new HashMap<>();
        scores.put("frustration", getDoubleValue(analysisNode, "frustration", 0.0));
        scores.put("satisfaction", getDoubleValue(analysisNode, "satisfaction", 0.5));
        scores.put("urgency", getDoubleValue(analysisNode, "urgency", 0.0));
        scores.put("confusion", getDoubleValue(analysisNode, "confusion", 0.0));
        scores.put("politeness", getDoubleValue(analysisNode, "politeness", 0.5));
        
        // Store emotion metadata as encoded doubles (for DynamoDB compatibility)
        String primaryEmotion = analysisNode.has("primary_emotion") 
            ? analysisNode.get("primary_emotion").asText() 
            : "neutral";
        String intensity = analysisNode.has("intensity") 
            ? analysisNode.get("intensity").asText() 
            : "low";
        
        // Encode as sentiment score for dashboard use
        double overallSentiment = calculateOverallSentiment(scores);
        scores.put("overall", overallSentiment);
        
        return scores;
    }
    
    private double getDoubleValue(JsonNode node, String field, double defaultValue) {
        if (node.has(field)) {
            JsonNode fieldNode = node.get(field);
            if (fieldNode.isNumber()) {
                return fieldNode.asDouble();
            } else if (fieldNode.isTextual()) {
                try {
                    return Double.parseDouble(fieldNode.asText());
                } catch (NumberFormatException e) {
                    return defaultValue;
                }
            }
        }
        return defaultValue;
    }
    
    private double calculateOverallSentiment(Map<String, Double> scores) {
        // Calculate weighted overall sentiment
        // High satisfaction and low frustration = positive
        // High frustration and low satisfaction = negative
        double satisfaction = scores.getOrDefault("satisfaction", 0.5);
        double frustration = scores.getOrDefault("frustration", 0.0);
        double politeness = scores.getOrDefault("politeness", 0.5);
        
        // Weight: 50% satisfaction, 30% (inverse) frustration, 20% politeness
        return (satisfaction * 0.5) + ((1.0 - frustration) * 0.3) + (politeness * 0.2);
    }
    
    private Map<String, Double> getDefaultScores() {
        Map<String, Double> scores = new HashMap<>();
        scores.put("frustration", 0.0);
        scores.put("satisfaction", 0.5);
        scores.put("urgency", 0.0);
        scores.put("confusion", 0.0);
        scores.put("politeness", 0.5);
        scores.put("overall", 0.5);
        return scores;
    }
    
    private String truncateBody(String body) {
        // Limit body to 2000 chars to stay within token limits
        if (body.length() > 2000) {
            return body.substring(0, 2000) + "...";
        }
        return body;
    }
}
