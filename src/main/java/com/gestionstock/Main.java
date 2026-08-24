package com.gestionstock;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/gestionstock/LoginView.fxml")
        );

        Scene scene = new Scene(loader.load(), 400, 450);

        // Conservation de votre feuille de style CSS
        if (getClass().getResource("/com/gestionstock/style.css") != null) {
            scene.getStylesheets().add(
                    getClass().getResource("/com/gestionstock/style.css").toExternalForm()
            );
        }

        stage.setTitle("Connexion - Gestion de Stock");
        stage.setScene(scene);
        stage.setResizable(false); // Optionnel : fige la taille de la fenêtre de login
        stage.show();
    }
}