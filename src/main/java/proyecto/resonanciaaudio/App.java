package proyecto.resonanciaaudio;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

import static javafx.application.Application.launch;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/cl/duoc/resonancia/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1120, 680);
        stage.setTitle("Resonancia Audio - Sistema de Cotizaciones y Ventas");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
