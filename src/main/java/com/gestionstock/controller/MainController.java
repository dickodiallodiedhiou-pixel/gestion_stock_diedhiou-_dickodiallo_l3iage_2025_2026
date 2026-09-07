package com.gestionstock.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;

import java.net.URL;

public class MainController {

    @FXML
    private StackPane contenuPrincipale;

    @FXML
    public void initialize() {
        afficherDashboard();
    }

    @FXML
    private void afficherDashboard() {
        chargerVue("/com/gestionstock/dashboard.fxml");
    }

    @FXML
    private void afficherProduits() {
        chargerVue("/com/gestionstock/produits.fxml");
    }

    @FXML
    private void afficherCategories() {
        chargerVue("/com/gestionstock/categories.fxml");
    }

    @FXML
    private void afficherFournisseurs() {
        chargerVue("/com/gestionstock/fournisseurs.fxml");
    }

    private void chargerVue(String cheminFxml) {
        try {
            URL resource = getClass().getResource(cheminFxml);
            if (resource == null) {
                throw new IllegalArgumentException("Le fichier FXML est introuvable : " + cheminFxml);
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Node vue = loader.load();
            // on force l'actualisation des données si la vue chargée est le dashboard
            Object controller = loader.getController();
            if (controller instanceof DashboardController dashboardController) {
                dashboardController.chargerDonnees();
            }

            contenuPrincipale.getChildren().clear();
            contenuPrincipale.getChildren().add(vue);
        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur de chargement");
            alert.setHeaderText("Impossible d'ouvrir la vue");
            alert.setContentText("Détails : " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
            alert.showAndWait();
        }
    }

    @FXML
    private void afficherMouvements() {
        chargerVue("/com/gestionstock/mouvements.fxml");
    }

    @FXML
    private void afficherStatistiques() {
        chargerVue("/com/gestionstock/StatistiquesView.fxml");
    }
}