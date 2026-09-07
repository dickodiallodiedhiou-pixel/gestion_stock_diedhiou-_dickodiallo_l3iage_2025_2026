package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.model.Produit;
import com.gestionstock.model.enums.TypeMouvement;
import com.gestionstock.model.Utilisateur;
import com.gestionstock.service.MouvementService;
import com.gestionstock.service.MouvementServiceImpl;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.ProduitServiceImpl;
import com.gestionstock.util.UserSession;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

public class DashboardController {

    @FXML private Label lblUtilisateur;
    @FXML private Label lblTotalProduits;
    @FXML private Label lblStockBas;
    @FXML private Label lblValeurStock;
    @FXML private Label lblMouvementsJour;

    @FXML private TableView<Produit> tableStockBas;
    @FXML private TableColumn<Produit, String> colNom;
    @FXML private TableColumn<Produit, Integer> colStock;
    @FXML private TableColumn<Produit, Integer> colStockMin;
    @FXML private TableColumn<Produit, String> colCategorie;

    private final ProduitService produitService = new ProduitServiceImpl();
    private final MouvementService mouvementService = new MouvementServiceImpl();

    @FXML
    public void initialize() {
        afficherUtilisateurConnecte();
        configurerTableau();
        chargerDonnees();
    }

    private void afficherUtilisateurConnecte() {
        Utilisateur user = UserSession.getInstance().getUtilisateurConnecte();
        if (user != null) {
            lblUtilisateur.setText("Connecté en tant que : " + user.getNom() + " (" + user.getRole() + ")");
        }
    }

    private void configurerTableau() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("quantiteStock"));
        colStockMin.setCellValueFactory(new PropertyValueFactory<>("quantiteMin"));

        colCategorie.setCellValueFactory(data -> {
            Categorie cat = data.getValue().getCategorie();
            return new SimpleStringProperty(cat != null ? cat.getNom() : "N/A");
        });
    }

    /**
     * Méthode publique pour permettre de rafraîchir le dashboard depuis MainController
     */
    public void chargerDonnees() {
        // statistiques calculé depuis la BDD
        long totalProduits = produitService.countTotalProduits();
        long stockBasCount = produitService.countStockBas();
        Double valeurTotale = produitService.getValeurTotaleStock();

        lblTotalProduits.setText(String.valueOf(totalProduits));
        lblStockBas.setText(String.valueOf(stockBasCount));

        // formatage en FCFA / Devise
        NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("fr", "SN"));
        lblValeurStock.setText(fmt.format(valeurTotale));

        // compter les mouvements du jour réels
        LocalDateTime debutJournee = LocalDate.now().atStartOfDay();
        LocalDateTime finJournee = LocalDate.now().plusDays(1).atStartOfDay();

        int totalMouvementsJour = mouvementService.findWithFilters(null, debutJournee, finJournee).size();
        lblMouvementsJour.setText(String.valueOf(totalMouvementsJour));

        // alerte stock bas
        List<Produit> alertes = produitService.findByStockBas();
        tableStockBas.setItems(FXCollections.observableArrayList(alertes));
    }

    @FXML
    private void seDeconnecter() {
        UserSession.getInstance().deconnecter();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionstock/LoginView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) lblUtilisateur.getScene().getWindow();
            stage.setTitle("Connexion - Gestion de Stock");
            stage.setScene(new Scene(root, 400, 450));
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}