module hr.java.project {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.slf4j;
    requires java.sql;
    requires javafx.graphics;
    requires javafx.base;

    opens project.production.javafx to javafx.graphics, javafx.fxml;
    opens project.employee.controllers to javafx.fxml, javafx.base;
    opens project.employee.model to javafx.base;
    opens project.employee.database to javafx.base;

    exports project.production.javafx;
    exports project.employee.controllers;
    exports project.employee.model;
    exports project.employee.enums;
    exports project.employee.database;
}
