module proyecto.resonanciaaudio {
    requires javafx.controls;
    requires javafx.fxml;


    opens proyecto.resonanciaaudio to javafx.fxml;
    exports proyecto.resonanciaaudio;
}