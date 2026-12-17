package cl.duoc.librovivo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.InputStream;
import java.net.URL;

/**
 * Carga la ventana principal definida en main-view.fxml.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        URL fxmlUrl = App.class.getResource("view/main-view.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró view/main-view.fxml en el classpath.");
        }

        // Quita la barra por defecto de Windows para usar tu barra personalizada con color y logo
        stage.initStyle(StageStyle.UNDECORATED);

        // Ícono de la ventana (ajusta "view/logo.png" al nombre y ruta real de tu imagen)
        InputStream iconStream = App.class.getResourceAsStream("view/logo.png");
        if (iconStream != null) {
            stage.getIcons().add(new Image(iconStream));
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(loader.load());
        stage.setTitle("RETROVAULT - CONTROL INVENTARIO");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}