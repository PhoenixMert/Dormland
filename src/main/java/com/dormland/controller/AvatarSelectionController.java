package com.dormland.controller;

// Remove animation imports that are no longer needed
import java.util.Random;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class AvatarSelectionController {

    @FXML
    private TabPane mainTabPane;

    @FXML
    private TabPane genderTabPane;

    @FXML
    private FlowPane maleAvatarsPane;

    @FXML
    private FlowPane femaleAvatarsPane;

    @FXML
    private FlowPane gradientsPane;

    @FXML
    private FlowPane colorsPane;

    @FXML
    private Button selectButton;

    private String selectedAvatarPath;
    private LinearGradient selectedGradient;
    private Color selectedColor;
    private String selectedType; // "avatar", "gradient", or "plain"
    private Object selectedObject; // The actual selected UI element (for applying/removing selection styling)

    // Callback for handling selection
    private Consumer<Object[]> callback;

    private static final int AVATAR_SIZE = 100;
    private static final int CIRCLE_SIZE = 100;
    private static final String[][] colorPairs = {
        {"#1a73e8", "#4285f4"}, // Blue
        {"#ea4335", "#ff7043"}, // Red
        {"#34a853", "#8bc34a"}, // Green
        {"#fbbc05", "#ffc107"}, // Yellow
        {"#673ab7", "#9c27b0"}, // Purple
        {"#009688", "#4db6ac"}, // Teal
        {"#ff5722", "#ff9800"}, // Orange
        {"#795548", "#a1887f"}, // Brown
        {"#4285f4", "#00acc1"}, // Blue-teal
        {"#9c27b0", "#e91e63"} // Purple-pink
    };

    private static final Color[] plainColors = {
        Color.web("#1a73e8"), // Blue
        Color.web("#ea4335"), // Red
        Color.web("#34a853"), // Green
        Color.web("#fbbc05"), // Yellow
        Color.web("#673ab7"), // Purple
        Color.web("#009688"), // Teal
        Color.web("#ff5722"), // Orange
        Color.web("#795548"), // Brown
        Color.web("#607d8b"), // Blue Grey
        Color.web("#9e9e9e") // Grey
    };

    @FXML
    public void initialize() {
        loadMaleAvatars();
        loadFemaleAvatars();
        createGradients();
        createColorOptions();

        // Enable select button only when an option is selected
        selectButton.setDisable(true);

        // Remove tab animations setup
    }

    /**
     * Load male avatar images from resources
     */
    private void loadMaleAvatars() {
        for (int i = 1; i <= 3; i++) {
            String imagePath = "/avatars/males/male" + i + ".png";
            addAvatarOption(maleAvatarsPane, imagePath);
        }
    }

    /**
     * Load female avatar images from resources
     */
    private void loadFemaleAvatars() {
        for (int i = 1; i <= 3; i++) {
            String imagePath = "/avatars/females/female" + i + ".png";
            addAvatarOption(femaleAvatarsPane, imagePath);
        }
    }

    /**
     * Add an avatar image option to the specified pane
     *
     * @param pane The pane to add the avatar to
     * @param imagePath The path to the avatar image
     */
    private void addAvatarOption(FlowPane pane, String imagePath) {
        try {
            Image image = new Image(getClass().getResourceAsStream(imagePath));

            // Create container for the image to enable proper styling and selection
            javafx.scene.layout.StackPane container = new javafx.scene.layout.StackPane();
            container.getStyleClass().add("avatar-option");
            container.setPrefWidth(AVATAR_SIZE);
            container.setPrefHeight(AVATAR_SIZE);
            container.setMinWidth(AVATAR_SIZE);
            container.setMinHeight(AVATAR_SIZE);
            container.setMaxWidth(AVATAR_SIZE);
            container.setMaxHeight(AVATAR_SIZE);

            // Create a circle clip to make the avatar round
            Circle clip = new Circle(AVATAR_SIZE / 2, AVATAR_SIZE / 2, AVATAR_SIZE / 2);
            container.setClip(clip);

            // Create the image view
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(AVATAR_SIZE);
            imageView.setFitHeight(AVATAR_SIZE);
            imageView.setPreserveRatio(true);

            // Center the image in the clip
            double widthRatio = AVATAR_SIZE / image.getWidth();
            double heightRatio = AVATAR_SIZE / image.getHeight();
            double scaleFactor = Math.max(widthRatio, heightRatio);

            imageView.setFitWidth(image.getWidth() * scaleFactor);
            imageView.setFitHeight(image.getHeight() * scaleFactor);

            // Add the image to the container
            container.getChildren().add(imageView);

            // Make the option selectable
            container.setOnMouseClicked(event -> {
                clearAllSelections();

                // Apply selection styling
                container.getStyleClass().add("avatar-option-selected");

                // Store selection data
                selectedAvatarPath = imagePath;
                selectedType = "avatar";
                selectedGradient = null;
                selectedColor = null;
                selectedObject = container;

                // Remove animation effect on selection
                selectButton.setDisable(false);
            });

            pane.getChildren().add(container);
        } catch (Exception e) {
            System.err.println("Error loading avatar image: " + e.getMessage());
        }
    }

    /**
     * Create gradient circle options
     */
    private void createGradients() {
        for (String[] colorPair : colorPairs) {
            LinearGradient gradient = createGradient(colorPair[0], colorPair[1]);

            // Create a container for the circle
            javafx.scene.layout.StackPane container = new javafx.scene.layout.StackPane();
            container.getStyleClass().add("avatar-option");
            container.setPrefWidth(CIRCLE_SIZE);
            container.setPrefHeight(CIRCLE_SIZE);
            container.setMinWidth(CIRCLE_SIZE);
            container.setMinHeight(CIRCLE_SIZE);
            container.setMaxWidth(CIRCLE_SIZE);
            container.setMaxHeight(CIRCLE_SIZE);

            // Create the gradient circle
            Circle circle = new Circle(CIRCLE_SIZE / 2);
            circle.setFill(gradient);

            // Add the circle to the container
            container.getChildren().add(circle);

            // Make the option selectable
            container.setOnMouseClicked(event -> {
                clearAllSelections();

                // Apply selection styling
                container.getStyleClass().add("avatar-option-selected");

                // Store selection data
                selectedGradient = gradient;
                selectedType = "gradient";
                selectedAvatarPath = null;
                selectedColor = null;
                selectedObject = container;

                // Remove animation effect on selection
                selectButton.setDisable(false);
            });

            gradientsPane.getChildren().add(container);
        }
    }

    /**
     * Create plain color circle options
     */
    private void createColorOptions() {
        for (Color color : plainColors) {
            // Create a container for the circle
            javafx.scene.layout.StackPane container = new javafx.scene.layout.StackPane();
            container.getStyleClass().add("avatar-option");
            container.setPrefWidth(CIRCLE_SIZE);
            container.setPrefHeight(CIRCLE_SIZE);
            container.setMinWidth(CIRCLE_SIZE);
            container.setMinHeight(CIRCLE_SIZE);
            container.setMaxWidth(CIRCLE_SIZE);
            container.setMaxHeight(CIRCLE_SIZE);

            // Create the color circle
            Circle circle = new Circle(CIRCLE_SIZE / 2);
            circle.setFill(color);

            // Add the circle to the container
            container.getChildren().add(circle);

            // Make the option selectable
            container.setOnMouseClicked(event -> {
                clearAllSelections();

                // Apply selection styling
                container.getStyleClass().add("avatar-option-selected");

                // Store selection data
                selectedColor = color;
                selectedType = "plain";
                selectedAvatarPath = null;
                selectedGradient = null;
                selectedObject = container;

                // Remove animation effect on selection
                selectButton.setDisable(false);
            });

            colorsPane.getChildren().add(container);
        }
    }

    /**
     * Clear all selection highlights
     */
    private void clearAllSelections() {
        // Clear avatar selections in male pane
        for (javafx.scene.Node node : maleAvatarsPane.getChildren()) {
            node.getStyleClass().remove("avatar-option-selected");
        }

        // Clear avatar selections in female pane
        for (javafx.scene.Node node : femaleAvatarsPane.getChildren()) {
            node.getStyleClass().remove("avatar-option-selected");
        }

        // Clear gradient selections
        for (javafx.scene.Node node : gradientsPane.getChildren()) {
            node.getStyleClass().remove("avatar-option-selected");
        }

        // Clear color selections
        for (javafx.scene.Node node : colorsPane.getChildren()) {
            node.getStyleClass().remove("avatar-option-selected");
        }
    }

    /**
     * Create a linear gradient from two colors
     *
     * @param startColorHex The start color in hex format
     * @param endColorHex The end color in hex format
     * @return A linear gradient object
     */
    private LinearGradient createGradient(String startColorHex, String endColorHex) {
        Color startColor = Color.web(startColorHex);
        Color endColor = Color.web(endColorHex);

        Stop[] stops = new Stop[]{
            new Stop(0, startColor),
            new Stop(1, endColor)
        };

        return new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE, stops);
    }

    /**
     * Generate a random gradient for new users
     *
     * @return A random linear gradient
     */
    public static LinearGradient getRandomGradient() {
        Random random = new Random();
        int index = random.nextInt(colorPairs.length);
        String startColorHex = colorPairs[index][0];
        String endColorHex = colorPairs[index][1];

        Color startColor = Color.web(startColorHex);
        Color endColor = Color.web(endColorHex);

        Stop[] stops = new Stop[]{
            new Stop(0, startColor),
            new Stop(1, endColor)
        };

        return new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE, stops);
    }

    /**
     * Handle the Cancel button click
     */
    @FXML
    private void handleCancel() {
        Stage stage = (Stage) selectButton.getScene().getWindow();
        stage.close();
    }

    /**
     * Handle the Select button click
     */
    @FXML
    private void handleSelect() {
        if (callback != null) {
            callback.accept(new Object[]{
                selectedAvatarPath, selectedGradient, selectedColor, selectedType
            });
        }

        Stage stage = (Stage) selectButton.getScene().getWindow();
        stage.close();
    }

    /**
     * Set a callback for when an avatar is selected
     *
     * @param callback A consumer that accepts the selection details
     */
    public void setCallback(Consumer<Object[]> callback) {
        this.callback = callback;
    }
}
