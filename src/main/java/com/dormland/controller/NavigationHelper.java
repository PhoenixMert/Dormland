package com.dormland.controller;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class NavigationHelper {

    private static double xOffset = 0;
    private static double yOffset = 0;
    
    /**
     * Switch to a completely new scene
     */
    public static void switchScene(Stage stage, String fxml) {
        try {
            // Load the title bar first to maintain our custom window decoration
            FXMLLoader titleLoader = new FXMLLoader(NavigationHelper.class.getResource("/fxml/TitleBar.fxml"));
            Parent titleBar = titleLoader.load();
            
            // Load the content
            FXMLLoader contentLoader = new FXMLLoader(NavigationHelper.class.getResource("/fxml/" + fxml));
            Parent content = contentLoader.load();
            
            // Create a BorderPane to hold the title bar and content
            BorderPane mainContainer = new BorderPane();
            mainContainer.setTop(titleBar);
            mainContainer.setCenter(content);
            
            // Create and set the scene
            Scene scene = new Scene(mainContainer);
            scene.getStylesheets().add(NavigationHelper.class.getResource("/styles/global.css").toExternalForm());
            stage.setScene(scene);
            
            // Setup window dragging
            setupWindowDragging(titleBar, stage);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Navigate to the student dashboard with proper layout
     */
    public static void navigateToStudentDashboard(Stage stage) {
        try {
            // First load the main layout with navigation bar
            FXMLLoader layoutLoader = new FXMLLoader(NavigationHelper.class.getResource("/fxml/StudentLayout.fxml"));
            Parent layoutRoot = layoutLoader.load();
            StudentLayoutController layoutController = layoutLoader.getController();

            // Create the scene with the layout (title bar already included in StudentLayout)
            Scene scene = new Scene(layoutRoot);
            scene.getStylesheets().add(NavigationHelper.class.getResource("/styles/global.css").toExternalForm());

            // Store the layout controller in scene properties for access by other controllers
            scene.getRoot().getProperties().put("layoutController", layoutController);

            // Set the scene
            stage.setScene(scene);

            // Then load the dashboard content inside the layout
            layoutController.loadScreen("/fxml/Dashboard.fxml");
            
            // Setup window dragging (find the titleBar in the layout)
            javafx.scene.Node titleBarNode = layoutRoot.lookup("#titleBar");
            if (titleBarNode instanceof Parent) {
                setupWindowDragging((Parent) titleBarNode, stage);
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Navigate to the admin dashboard with proper layout
     */
    public static void navigateToAdminDashboard(Stage stage) {
        try {
            // Load the title bar first to maintain our custom window decoration
            FXMLLoader titleLoader = new FXMLLoader(NavigationHelper.class.getResource("/fxml/TitleBar.fxml"));
            Parent titleBar = titleLoader.load();
            
            // Load the AdminDashboard content
            FXMLLoader contentLoader = new FXMLLoader(NavigationHelper.class.getResource("/fxml/AdminDashboard.fxml"));
            Parent content = contentLoader.load();
            
            // Create a BorderPane to hold the title bar and content
            BorderPane mainContainer = new BorderPane();
            mainContainer.setTop(titleBar);
            mainContainer.setCenter(content);
            
            // Create and set the scene
            Scene scene = new Scene(mainContainer);
            scene.getStylesheets().add(NavigationHelper.class.getResource("/styles/global.css").toExternalForm());
            stage.setScene(scene);
            
            // Setup window dragging
            setupWindowDragging(titleBar, stage);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Sets up the window dragging functionality for the custom title bar
     * 
     * @param titleBar The title bar element to make draggable
     * @param stage The application stage to drag
     */
    private static void setupWindowDragging(Parent titleBar, Stage stage) {
        titleBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        
        titleBar.setOnMouseDragged(event -> {
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });
    }
}
