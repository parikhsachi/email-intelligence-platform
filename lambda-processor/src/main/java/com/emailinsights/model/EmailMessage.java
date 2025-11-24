package com.emailinsights.model;

/**
 * Represents an email message for analysis.
 * Contains the core email data needed for sentiment and topic extraction.
 */
public class EmailMessage {
    
    private String messageId;
    private long timestamp;
    private String from;
    private String to;
    private String subject;
    private String body;
    private boolean isReply;
    private String inReplyTo;
    
    public EmailMessage() {
    }
    
    public EmailMessage(String messageId, long timestamp, String from, String subject, String body) {
        this.messageId = messageId;
        this.timestamp = timestamp;
        this.from = from;
        this.subject = subject;
        this.body = body;
    }
    
    // Getters and Setters
    
    public String getMessageId() {
        return messageId;
    }
    
    public void setMessageId(String messageId) {
        this.messageId = messageId;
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
    
    public String getTo() {
        return to;
    }
    
    public void setTo(String to) {
        this.to = to;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getBody() {
        return body;
    }
    
    public void setBody(String body) {
        this.body = body;
    }
    
    public boolean isReply() {
        return isReply;
    }
    
    public void setReply(boolean reply) {
        isReply = reply;
    }
    
    public String getInReplyTo() {
        return inReplyTo;
    }
    
    public void setInReplyTo(String inReplyTo) {
        this.inReplyTo = inReplyTo;
    }
    
    @Override
    public String toString() {
        return "EmailMessage{" +
                "messageId='" + messageId + '\'' +
                ", timestamp=" + timestamp +
                ", from='" + from + '\'' +
                ", subject='" + subject + '\'' +
                ", bodyLength=" + (body != null ? body.length() : 0) +
                '}';
    }
}
