module com.senac.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires org.slf4j;

    exports com.senac.demo;
    exports com.senac.demo.controllers;

    opens com.senac.demo            to javafx.fxml;
    opens com.senac.demo.controllers to javafx.fxml;
    // javafx.base precisa abrir os models para usar PropertyValueFactory via reflexão
    opens com.senac.demo.models     to javafx.base;
}