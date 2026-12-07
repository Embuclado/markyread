package com.markyread.app;

import com.markyread.controller.PrincipalController;
import com.markyread.persistence.BibliotecaRepository;
import com.markyread.persistence.MarcadorDAOImpl;
import com.markyread.persistence.PublicacionDAOImpl;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        BibliotecaRepository repository = new BibliotecaRepository(
                new PublicacionDAOImpl(),
                new MarcadorDAOImpl()
        );

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/markyread/view/principal-view.fxml"));
        Parent root = loader.load();

        PrincipalController controller = loader.getController();
        controller.setRepository(repository);

        Scene scene = new Scene(root);
        URL cssUrl = getClass().getResource("/com/markyread/view/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("MarkyRead - Sistema de Gestión de Lecturas y Highlights");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}