package proyecto.resonanciaaudio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("Main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Resonancia Audio — Registro de artículos");
        stage.setScene(scene);
        stage.show();
    }
}