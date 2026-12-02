module proyecto.resonanciaaudio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens proyecto.resonanciaaudio to javafx.fxml;
    exports proyecto.resonanciaaudio;
}