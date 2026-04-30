module com.senac.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.sql;

    exports com.senac.demo;
    exports com.senac.demo.controllers;

    opens com.senac.demo to javafx.fxml;
    opens com.senac.demo.controllers to javafx.fxml;
    opens com.senac.demo.models     to javafx.base;
}