// src/main/java/com/dormland/MainApp.java
package com.dormland;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.dormland.model.Facility;
import com.dormland.service.FacilityService;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class MainApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(MainApp.class.getName());
    private double xOffset = 0;
    private double yOffset = 0;

    @Override
    public void start(Stage primaryStage) {
        try {
            // Test Supabase connection
            testSupabaseConnection();
            
            // Load the title bar
            FXMLLoader titleLoader = new FXMLLoader(getClass().getResource("/fxml/TitleBar.fxml"));
            Parent titleBar = titleLoader.load();
            
            // Load the login page as the starting point
            FXMLLoader contentLoader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Parent content = contentLoader.load();

            // Create a main container with title bar at top and content in center
            BorderPane mainContainer = new BorderPane();
            mainContainer.setTop(titleBar);
            mainContainer.setCenter(content);

            // Create scene and add global stylesheet
            Scene scene = new Scene(mainContainer, 1024, 768);
            scene.getStylesheets().add(getClass().getResource("/styles/global.css").toExternalForm());

            // Configure window dragging
            setupWindowDragging(titleBar, primaryStage);

            // Configure and show stage with no default decoration
            primaryStage.initStyle(StageStyle.UNDECORATED);
            primaryStage.setTitle("DormLand - Login");
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.printf("Failed to load application resources: %s%n", e.getMessage());
            e.printStackTrace();
        } catch (IllegalStateException e) {
            System.err.printf("Application configuration error: %s%n", e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.printf("Unexpected error starting application: %s%n", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Test the Supabase connection on application startup
     */
    private void testSupabaseConnection() {
        // Run the test in a separate thread to avoid blocking the JavaFX thread
        new Thread(() -> {
            try {
                LOGGER.info("Testing Supabase connection for facilities...");
                FacilityService facilityService = FacilityService.getInstance();
                
                facilityService.getAllFacilities()
                    .thenAccept(facilities -> {
                        if (facilities == null || facilities.isEmpty()) {
                            LOGGER.info("Connection successful but no facilities found in database");
                        } else {
                            LOGGER.info("Supabase connection successful! Found " + facilities.size() + " facilities:");
                            for (Facility facility : facilities) {
                                LOGGER.info(String.format("Facility: %s, Type: %s, Location: %s", 
                                    facility.getName(), facility.getType(), facility.getLocation()));
                            }
                        }
                    })
                    .exceptionally(ex -> {
                        LOGGER.log(Level.SEVERE, "Supabase connection test failed", ex);
                        Platform.runLater(() -> {
                            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                                javafx.scene.control.Alert.AlertType.ERROR);
                            alert.setTitle("Database Connection Error");
                            alert.setHeaderText("Failed to connect to Supabase");
                            alert.setContentText("Check the SUPABASE_URL and SUPABASE_ANON_KEY environment variables.\n" + 
                                                "Error: " + ex.getMessage());
                            alert.showAndWait();
                        });
                        return null;
                    });
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error running Supabase connection test", e);
            }
        }).start();
    }
    
    /**
     * Sets up the window dragging functionality for the custom title bar
     * 
     * @param titleBar The title bar element
     * @param stage The application stage
     */
    private void setupWindowDragging(Parent titleBar, Stage stage) {
        titleBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        
        titleBar.setOnMouseDragged(event -> {
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });
    }

    /**
     * Load a resource from the classpath in a reliable way
     * This method serves as a central utility for loading resources
     * 
     * @param path The path to the resource, should start with /
     * @return URL to the resource, or null if not found
     */
    public static java.net.URL getResource(String path) {
        // Normalize the path to ensure it starts with /
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        
        System.out.println("Loading resource: " + normalizedPath);
        
        // Try different loading strategies
        java.net.URL resource = null;
        
        // Try loading with the MainApp class (most reliable)
        resource = MainApp.class.getResource(normalizedPath);
        
        if (resource != null) {
            System.out.println("Resource found with MainApp.class.getResource(): " + resource);
            return resource;
        }
        
        // Try with class loader without leading slash
        String pathWithoutLeadingSlash = normalizedPath.substring(1);
        resource = MainApp.class.getClassLoader().getResource(pathWithoutLeadingSlash);
        
        if (resource != null) {
            System.out.println("Resource found with ClassLoader (no leading slash): " + resource);
            return resource;
        }
        
        // Try with Thread context class loader
        resource = Thread.currentThread().getContextClassLoader().getResource(pathWithoutLeadingSlash);
        
        if (resource != null) {
            System.out.println("Resource found with Thread context ClassLoader: " + resource);
            return resource;
        }
        
        // If all attempts failed
        System.err.println("Could not find resource: " + normalizedPath);
        return null;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
