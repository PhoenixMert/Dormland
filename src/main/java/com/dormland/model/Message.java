// src/main/java/com/dormland/model/Message.java
package com.dormland.model;

import java.time.LocalDateTime;

public class Message {

    private String messageID;
    private User sender, receiver;
    private String content;
    private boolean isAnonymous;
    private LocalDateTime timestamp;
    private boolean read;

    public Message(String id, User sender, User receiver, String content, boolean anon) {
        this.messageID = id;
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.isAnonymous = anon;
        this.timestamp = LocalDateTime.now();
        this.read = false;
    }

    public void setRead(boolean r) {
        this.read = r;
    }

    // getters...
    public User getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }
}
