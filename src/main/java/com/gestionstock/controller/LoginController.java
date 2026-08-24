package com.gestionstock.controller;

import com.gestionstock.model.Utilisateur;
import com.gestionstock.service.UtilisateurService;
import com.gestionstock.service.UtilisateurServiceImpl;
import com.gestionstock.util.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.util.Optional;

public class LoginController {

    @FXML
    private TextField champEmail;
    @FXML
    private PasswordField champMotDePasse;
    @FXML
    private Label lblErreur;

    private final UtilisateurService utilisateurService = new UtilisateurServiceImpl();

    @FXML
    private void seConnecter() {
        String email = champEmail.getText() != null ? champEmail.getText().trim() : "";
        String motDePasse = champMotDePasse.getText() != null ? champMotDePasse.getText() : "";

        if (email.isEmpty() || motDePasse.isEmpty()) {
            lblErreur.setText("Veuillez remplir tous les champs.");
            return;
        }

        Optional<Utilisateur> utilisateurOpt = utilisateurService.authentifier(email, motDePasse);

        if (utilisateurOpt.isPresent()) {
            // Enregistrement de l'utilisateur dans la session globale
            UserSession.getInstance().setUtilisateurConnecte(utilisateurOpt.get());

            // Redirection vers le tableau de bord principal
            ouvrirFenetrePrincipale();
        } else {
            lblErreur.setText("Email ou mot de passe incorrect (ou compte inactif).");
        }
    }

    @FXML
    private void gererToucheEntree(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            seConnecter();
        }
    }

    private void ouvrirFenetrePrincipale() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionstock/main.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) champEmail.getScene().getWindow();
            stage.setTitle("Gestion Stock - Tableau de bord");
            stage.setScene(new Scene(root, 900, 600));
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) {
            lblErreur.setText("Erreur lors du chargement de l'application.");
            e.printStackTrace();
        }
    }
}