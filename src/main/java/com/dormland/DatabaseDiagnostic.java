package com.dormland;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import javafx.application.Application;
import javafx.stage.Stage;
import java.util.Scanner;

/**
 * A diagnostic tool to check and fix Supabase database issues.
 * Run this to check if your database has the correct structure for room assignments.
 */
public class DatabaseDiagnostic extends Application {

    // Supabase connection details
    private static final String SUPABASE_URL = "https://eyjhegleboldaosulepc.supabase.co";
    private static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImV5amhlZ2xlYm9sZGFvc3VsZXBjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDYzNzEyMTQsImV4cCI6MjA2MTk0NzIxNH0.8c85y30tXOl-Q_KfqETVwoSUnSxzKVDIb9rp6HLatOs";
    
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void start(Stage primaryStage) {
        System.out.println("=== DormLand Database Diagnostic Tool ===");
        runDiagnostics();
    }

    private void runDiagnostics() {
        try {
            // Check if students table exists and has the correct structure
            System.out.println("\nChecking students table structure...");
            checkStudentsTable();
            
            // Show user options
            showOptions();
            
        } catch (Exception e) {
            System.err.println("Error during diagnostics: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void checkStudentsTable() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(SUPABASE_URL + "/rest/v1/students?limit=1"))
            .header("apikey", SUPABASE_KEY)
            .header("Authorization", "Bearer " + SUPABASE_KEY)
            .header("Content-Type", "application/json")
            .GET()
            .build();
            
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            JsonNode jsonNode = objectMapper.readTree(response.body());
            if (jsonNode.isArray()) {
                System.out.println("✓ Students table exists");
                
                // Check if it has at least one record
                if (jsonNode.size() > 0) {
                    JsonNode firstStudent = jsonNode.get(0);
                    System.out.println("✓ Students table has records");
                    
                    // Check if room-related fields exist
                    boolean hasRoomNumber = firstStudent.has("room_number");
                    boolean hasBuildingName = firstStudent.has("building_name");
                    boolean hasFloor = firstStudent.has("floor");
                    
                    System.out.println("  Room number field exists: " + (hasRoomNumber ? "✓" : "✗"));
                    System.out.println("  Building name field exists: " + (hasBuildingName ? "✓" : "✗"));
                    System.out.println("  Floor field exists: " + (hasFloor ? "✓" : "✗"));
                    
                    if (!hasRoomNumber || !hasBuildingName || !hasFloor) {
                        System.out.println("\n⚠️ Missing fields for room assignment! This is likely causing your issue.");
                    }
                } else {
                    System.out.println("⚠️ Students table exists but has no records");
                }
            }
        } else {
            System.out.println("✗ Students table doesn't exist or can't be accessed. Status code: " + response.statusCode());
        }
    }
    
    private void showOptions() {
        System.out.println("\nWhat would you like to do?");
        System.out.println("1. Update students table structure (add room-related columns)");
        System.out.println("2. View rooms assigned to students");
        System.out.println("3. Exit");
        
        Scanner scanner = new Scanner(System.in);
        System.out.print("\nSelect an option (1-3): ");
        String option = scanner.nextLine();
        
        try {
            switch (option) {
                case "1":
                    updateTableStructure();
                    break;
                case "2":
                    viewRoomAssignments();
                    break;
                case "3":
                    System.out.println("Exiting...");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
                    showOptions();
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void updateTableStructure() throws Exception {
        System.out.println("\nThis operation will add room_number, building_name, and floor columns to the students table if they don't exist.");
        System.out.println("NOTE: This is a SQL operation that can't be performed with the Supabase REST API directly.");
        System.out.println("Please visit your Supabase dashboard and use the SQL editor to run these commands:");
        
        System.out.println("\n-- Run these SQL commands in your Supabase dashboard SQL editor:");
        System.out.println("ALTER TABLE students ADD COLUMN IF NOT EXISTS room_number text;");
        System.out.println("ALTER TABLE students ADD COLUMN IF NOT EXISTS building_name text;");
        System.out.println("ALTER TABLE students ADD COLUMN IF NOT EXISTS floor integer;");
        
        System.out.println("\nAfter running these commands, press Enter to continue...");
        new Scanner(System.in).nextLine();
        
        checkStudentsTable();
        showOptions();
    }
    
    private void viewRoomAssignments() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(SUPABASE_URL + "/rest/v1/students?select=id,name,email,room_number,building_name,floor"))
            .header("apikey", SUPABASE_KEY)
            .header("Authorization", "Bearer " + SUPABASE_KEY)
            .header("Content-Type", "application/json")
            .GET()
            .build();
            
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            JsonNode jsonNode = objectMapper.readTree(response.body());
            if (jsonNode.isArray()) {
                System.out.println("\n=== STUDENT ROOM ASSIGNMENTS ===");
                System.out.println("ID\tName\tEmail\tRoom\tBuilding\tFloor");
                System.out.println("--------------------------------------------------------------------------");
                
                for (JsonNode student : jsonNode) {
                    String id = student.has("id") ? student.get("id").asText() : "N/A";
                    String name = student.has("name") ? student.get("name").asText() : "N/A";
                    String email = student.has("email") ? student.get("email").asText() : "N/A";
                    String room = student.has("room_number") && !student.get("room_number").isNull() ? 
                                 student.get("room_number").asText() : "None";
                    String building = student.has("building_name") && !student.get("building_name").isNull() ? 
                                     student.get("building_name").asText() : "None";
                    String floor = student.has("floor") && !student.get("floor").isNull() ? 
                                  student.get("floor").asText() : "None";
                    
                    System.out.println(id + "\t" + name + "\t" + email + "\t" + room + "\t" + building + "\t" + floor);
                }
            }
        } else {
            System.out.println("Error: Couldn't retrieve students. Status code: " + response.statusCode());
            System.out.println("Response: " + response.body());
        }
        
        System.out.println("\nPress Enter to continue...");
        new Scanner(System.in).nextLine();
        showOptions();
    }

    public static void main(String[] args) {
        launch(args);
    }
}