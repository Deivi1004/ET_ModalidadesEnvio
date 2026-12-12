package cl.duoc.modalidades;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(
                Objects.requireNonNull(getClass().getResource("/modalidades_view.fxml"))
        );

        Scene scene = new Scene(root, 920, 560);
        stage.setTitle("Gestión de Modalidades de Envío");
        stage.setScene(scene);
        stage.setMinWidth(840);
        stage.setMinHeight(500);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}