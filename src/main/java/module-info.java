module cl.duoc.modalidades {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.modalidades to javafx.fxml;
    opens cl.duoc.modalidades.controller to javafx.fxml;
    opens cl.duoc.modalidades.model to javafx.base;

    exports cl.duoc.modalidades;
    exports cl.duoc.modalidades.controller;
    exports cl.duoc.modalidades.model;
}