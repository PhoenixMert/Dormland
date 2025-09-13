// src/main/java/com/dormland/service/Navigatable.java
package com.dormland.service;

import com.dormland.model.NavigationGraph;

public interface Navigatable {

    String[] getPath(String start, String destination);

    void updateGraph(NavigationGraph graph);
}
