module proyecto.resonanciaaudio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens proyecto.resonanciaaudio to javafx.fxml;
    opens proyecto.resonanciaaudio.controller to javafx.fxml;
    opens proyecto.resonanciaaudio.modelo to javafx.base, javafx.fxml;

    exports proyecto.resonanciaaudio;
    exports proyecto.resonanciaaudio.controller;
    exports proyecto.resonanciaaudio.modelo;
    exports proyecto.resonanciaaudio.dao;
    exports proyecto.resonanciaaudio.conexion;
}