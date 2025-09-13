module com.dormland {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires java.sql; // Added for DatabaseService
    requires java.logging; // Added for DatabaseService and ReservationController
    requires java.net.http; // Added for HTTP client in AuthService
    requires com.fasterxml.jackson.databind; // Added for JSON processing in AuthService
    
    opens com.dormland to javafx.fxml;
    opens com.dormland.controller to javafx.fxml;
    opens com.dormland.model to javafx.base;
    
    exports com.dormland;
    exports com.dormland.controller;
    exports com.dormland.model;
}
