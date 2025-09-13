package com.dormland;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * A simple utility class to view the database schema.
 * Run this class to see your database structure.
 */
public class DatabaseSchemaViewer {

    // Supabase connection details
    private static final String SUPABASE_URL = "https://eyjhegleboldaosulepc.supabase.co";
    private static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImV5amhlZ2xlYm9sZGFvc3VsZXBjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDYzNzEyMTQsImV4cCI6MjA2MTk0NzIxNH0.8c85y30tXOl-Q_KfqETVwoSUnSxzKVDIb9rp6HLatOs";
    
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    public static void main(String[] args) {
        System.out.println("=== DormLand Database Schema Viewer ===");
        
        try {
            // Get list of tables
            List<String> tables = getTables();
            System.out.println("\nDatabase Tables:");
            System.out.println("----------------");
            for (String table : tables) {
                System.out.println(table);
            }
            
            // Focus on students table
            System.out.println("\nStudents Table Structure:");
            System.out.println("-------------------------");
            viewTableStructure("students");
            
            // Show sample student data
            System.out.println("\nSample Student Data:");
            System.out.println("-------------------");
            viewSampleData("students");
            
            // Focus on room-related tables if they exist
            for (String table : tables) {
                if (table.toLowerCase().contains("room") || 
                    table.toLowerCase().contains("building") ||
                    table.toLowerCase().contains("dorm")) {
                    System.out.println("\n" + table + " Table Structure:");
                    System.out.println("-".repeat(table.length() + 16));
                    viewTableStructure(table);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static List<String> getTables() throws Exception {
        List<String> tables = new ArrayList<>();
        
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(SUPABASE_URL + "/rest/v1/?include=tables"))
            .header("apikey", SUPABASE_KEY)
            .header("Authorization", "Bearer " + SUPABASE_KEY)
            .GET()
            .build();
            
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            System.out.println("Database connection successful");
            
            // Parse the response to extract table names
            JsonNode rootNode = objectMapper.readTree(response.body());
            if (rootNode.has("definitions")) {
                JsonNode definitions = rootNode.get("definitions");
                definitions.fieldNames().forEachRemaining(tables::add);
            }
        } else {
            System.out.println("Failed to connect to database. Status code: " + response.statusCode());
            System.out.println("Response: " + response.body());
        }
        
        return tables;
    }
    
    private static void viewTableStructure(String tableName) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(SUPABASE_URL + "/rest/v1/" + tableName + "?limit=0"))
            .header("apikey", SUPABASE_KEY)
            .header("Authorization", "Bearer " + SUPABASE_KEY)
            .header("Prefer", "return=representation")
            .GET()
            .build();
            
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            try {
                // Try to get column names from the response headers
                String rangeHeader = response.headers().firstValue("Content-Range").orElse("");
                System.out.println("Table size: " + rangeHeader);
                
                // Get column info from a sample record
                HttpRequest sampleRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/" + tableName + "?limit=1"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .GET()
                    .build();
                    
                HttpResponse<String> sampleResponse = httpClient.send(sampleRequest, HttpResponse.BodyHandlers.ofString());
                
                if (sampleResponse.statusCode() == 200) {
                    JsonNode sampleData = objectMapper.readTree(sampleResponse.body());
                    
                    if (sampleData.isArray() && sampleData.size() > 0) {
                        JsonNode firstRecord = sampleData.get(0);
                        System.out.println("Columns:");
                        
                        firstRecord.fieldNames().forEachRemaining(field -> {
                            String type = firstRecord.get(field).isTextual() ? "text" :
                                         firstRecord.get(field).isNumber() ? "number" :
                                         firstRecord.get(field).isBoolean() ? "boolean" :
                                         firstRecord.get(field).isNull() ? "unknown (null)" :
                                         firstRecord.get(field).isObject() ? "object" :
                                         firstRecord.get(field).isArray() ? "array" : "unknown";
                                         
                            System.out.println("  - " + field + " (" + type + ")");
                        });
                    } else {
                        System.out.println("Table exists but is empty");
                    }
                }
            } catch (Exception e) {
                System.out.println("Error getting table structure: " + e.getMessage());
            }
        } else {
            System.out.println("Failed to access table. Status code: " + response.statusCode());
        }
    }
    
    private static void viewSampleData(String tableName) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(SUPABASE_URL + "/rest/v1/" + tableName + "?limit=3"))
            .header("apikey", SUPABASE_KEY)
            .header("Authorization", "Bearer " + SUPABASE_KEY)
            .GET()
            .build();
            
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            JsonNode data = objectMapper.readTree(response.body());
            
            if (data.isArray()) {
                if (data.size() > 0) {
                    // Print the data in formatted JSON
                    String formattedJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);
                    System.out.println(formattedJson);
                } else {
                    System.out.println("Table is empty");
                }
            }
        } else {
            System.out.println("Failed to get sample data. Status code: " + response.statusCode());
        }
    }
}