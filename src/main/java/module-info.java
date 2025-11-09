module com.smartshopper {
        requires javafx.controls;
        requires javafx.fxml;
        requires java.sql;

        opens com.smartshopper to javafx.fxml;
        exports com.smartshopper;
        exports com.smartshopper.model;
        exports com.smartshopper.storage;
        }