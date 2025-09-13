// src/main/java/com/dormland/service/Updatable.java
package com.dormland.service;

public interface Updatable {

    void updateStatus(Object entity, String status);

    void notifySubscribers(Object entity, String status);
}
