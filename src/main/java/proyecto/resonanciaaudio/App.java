package proyecto.resonanciaaudio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import proyecto.resonanciaaudio.controller.MainController;
import proyecto.resonanciaaudio.dao.ArticuloJdbcDAO;
import proyecto.resonanciaaudio.repository.ArticuloRepository;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("Main-view.fxml"));
        Scene scene = new Scene(loader.load());

        // Punto de armado: se crea la implementación concreta del DAO y se inyecta en el Repository.
        // Así ni el Repository ni el controlador conocen ArticuloJdbcDAO.
        ArticuloRepository repository = new ArticuloRepository(new ArticuloJdbcDAO());
        MainController controller = loader.getController();
        controller.setRepository(repository);

        stage.setTitle("Resonancia Audio — Registro de artículos");
        stage.setScene(scene);
        stage.show();
    }
}