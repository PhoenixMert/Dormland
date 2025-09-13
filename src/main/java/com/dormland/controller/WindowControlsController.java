package com.dormland.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.shape.SVGPath;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Controller for window control buttons (minimize, maximize, close)
 */
public class WindowControlsController {

    @FXML
    private Button minimizeBtn;

    @FXML
    private Button maximizeBtn;

    @FXML
    private SVGPath maximizeIcon;

    @FXML
    private Button closeBtn;

    private boolean isMaximized = false;
    private double lastX = 0;
    private double lastY = 0;
    private double lastWidth = 0;
    private double lastHeight = 0;
    private String osName = System.getProperty("os.name").toLowerCase();
    private boolean isMacOS = osName.contains("mac");

    /**
     * Minimizes the application window
     */
    @FXML
    private void handleMinimize() {
        Stage stage = getStage();
        if (stage != null) {
            stage.setIconified(true);
        }
    }

    /**
     * Toggles between maximized and restored window state Uses a custom
     * implementation for macOS
     */
    @FXML
    private void handleMaximize() {
        Stage stage = getStage();
        if (stage != null) {
            if (isMacOS) {
                // Mac-specific solution with manual size management
                handleMacOSMaximize(stage);
            } else {
                // Default behavior for other OS
                isMaximized = !isMaximized;
                stage.setMaximized(isMaximized);
            }

            // Change icon based on maximized state
            if (isMaximized) {
                // Show restore icon (smaller rectangle)
                maximizeIcon.setContent("M4,8H8V4H20V16H16V20H4V8M8,16V8H16V16H8Z");
            } else {
                // Show maximize icon (full rectangle)
                maximizeIcon.setContent("M4,4H20V20H4V4M6,8V18H18V8H6Z");
            }
        }
    }

    /**
     * Custom maximize handler for macOS Uses manual window sizing rather than
     * stage.setMaximized
     */
    private void handleMacOSMaximize(Stage stage) {
        if (!isMaximized) {
            // Store current position and size
            lastX = stage.getX();
            lastY = stage.getY();
            lastWidth = stage.getWidth();
            lastHeight = stage.getHeight();

            // Get screen size and set stage to fill the available space
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

            // Set a delay to avoid animation glitches
            Platform.runLater(() -> {
                stage.setX(screenBounds.getMinX());
                stage.setY(screenBounds.getMinY());
                stage.setWidth(screenBounds.getWidth());
                stage.setHeight(screenBounds.getHeight());
            });

            isMaximized = true;
        } else {
            // Restore to previous size and position
            Platform.runLater(() -> {
                stage.setX(lastX);
                stage.setY(lastY);
                stage.setWidth(lastWidth);
                stage.setHeight(lastHeight);
            });

            isMaximized = false;
        }
    }

    /**
     * Closes the application window
     */
    @FXML
    private void handleClose() {
        Stage stage = getStage();
        if (stage != null) {
            stage.close();
        }
    }

    /**
     * Get the current stage from any of the window control buttons
     *
     * @return Stage object or null if not available
     */
    private Stage getStage() {
        if (minimizeBtn.getScene() != null) {
            return (Stage) minimizeBtn.getScene().getWindow();
        }
        return null;
    }
}
