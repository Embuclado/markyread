module com.markyread {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.markyread.app to javafx.fxml;
    opens com.markyread.controller to javafx.fxml;
    opens com.markyread.model to javafx.base;

    exports com.markyread.app;
    exports com.markyread.controller;
    exports com.markyread.model;
    exports com.markyread.exception;
    exports com.markyread.persistence;
}