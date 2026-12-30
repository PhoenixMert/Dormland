module com.dormland {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires java.logging;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    
    opens com.dormland to javafx.fxml;
    opens com.dormland.controller to javafx.fxml;
    opens com.dormland.model to javafx.base;
    
    exports com.dormland;
    exports com.dormland.controller;
    exports com.dormland.model;
}
