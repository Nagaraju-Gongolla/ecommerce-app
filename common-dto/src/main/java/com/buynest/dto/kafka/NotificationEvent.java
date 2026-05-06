package com.buynest.dto.kafka;

import java.time.LocalDateTime;

public class NotificationEvent {
    private String id;
    private String userId;
    private String type;
    private String subject;
    private String message;
    private String channel; // EMAIL, SMS, PUSH
    private LocalDateTime timestamp;
    private String status;

    public NotificationEvent() {}

    public NotificationEvent(String id, String userId, String type, String subject, 
                           String message, String channel, LocalDateTime timestamp, String status) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.subject = subject;
        this.message = message;
        this.channel = channel;
        this.timestamp = timestamp;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
