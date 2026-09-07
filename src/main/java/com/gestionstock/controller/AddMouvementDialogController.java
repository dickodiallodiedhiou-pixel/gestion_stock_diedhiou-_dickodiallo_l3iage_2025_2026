package com.gestionstock.controller;

import com.gestionstock.model.Mouvement;
import com.gestionstock.model.Produit;
import com.gestionstock.model.enums.TypeMouvement;
import com.gestionstock.service.MouvementService;
import com.gestionstock.service.MouvementServiceImpl;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.ProduitServiceImpl;
import com.gestionstock.util.UserSession;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;

public class AddMouvementDialogController {

    @FXML private ComboBox<Produit> cmbProduit;
    @FXML private RadioButton rbEntree;
    @FXML private RadioButton rbSortie;
    @FXML private ToggleGroup groupType;
    @FXML private TextField txtQuantite;
    @FXML private Label lblApercuStock;
    @FXML private TextArea txtMotif;
    @FXML private Label lblErreur;

    private final ProduitService produitService = new ProduitServiceImpl();
    private final MouvementService mouvementService = new MouvementServiceImpl();
    private boolean sauvegardeReussie = false;

    @FXML
    public void initialize() {
        cmbProduit.setItems(FXCollections.observableArrayList(produitService.findAllProduits()));
        cmbProduit.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Produit item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom() + " (Stock actuel: " + item.getQuantiteStock() + ")");
            }
        });
        cmbProduit.setButtonCell(cmbProduit.getCellFactory().call(null));

        cmbProduit.valueProperty().addListener((obs, oldVal, newVal) -> calculerApercuStock());

        // Empêche la saisie de caractères non numériques
        txtQuantite.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.matches("\\d*")) {
                txtQuantite.setText(oldVal);
            }
            calculerApercuStock();
        });

        groupType.selectedToggleProperty().addListener((obs, oldVal, newVal) -> calculerApercuStock());
    }

    private void calculerApercuStock() {
        Produit produit = cmbProduit.getValue();
        if (produit == null) {
            lblApercuStock.setText("Actuel: - | Résultant: -");
            return;
        }

        int stockActuel = produit.getQuantiteStock();
        int quantiteSaisie = 0;

        try {
            if (!txtQuantite.getText().trim().isEmpty()) {
                quantiteSaisie = Integer.parseInt(txtQuantite.getText().trim());
            }
        } catch (NumberFormatException ignored) {}

        boolean isEntree = rbEntree.isSelected();
        int stockResultant = isEntree ? (stockActuel + quantiteSaisie) : (stockActuel - quantiteSaisie);

        if (stockResultant < 0) {
            lblApercuStock.setText("Actuel: " + stockActuel + " | Résultant: " + stockResultant + " (Insuffisant !)");
            lblApercuStock.setStyle("-fx-font-weight: bold; -fx-text-fill: red;");
        } else {
            lblApercuStock.setText("Actuel: " + stockActuel + " | Résultant: " + stockResultant);
            lblApercuStock.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        }
    }

    @FXML
    public void valider() {
        lblErreur.setText("");
        Produit produit = cmbProduit.getValue();
        // Validation produit
        if (produit == null) {
            lblErreur.setText("Veuillez choisir un produit.");
            return;
        }

        //Validation quantité
        int quantite;
        try {
            quantite = Integer.parseInt(txtQuantite.getText().trim());
            if (quantite <= 0) {
                lblErreur.setText("La quantité doit être un entier strictly positif (> 0).");
                return;
            }
        } catch (NumberFormatException e) {
            lblErreur.setText("La quantité doit être un entier valide.");
            return;
        }

        boolean isSortie = rbSortie.isSelected();
        String motif = txtMotif.getText().trim();

        // Validé motif pour SORTIE
        if (isSortie && motif.isEmpty()) {
            lblErreur.setText("Le motif est obligatoire pour une SORTIE.");
            return;
        }

        // Refusé la SORTIE si stock insuffisant
        if (isSortie && quantite > produit.getQuantiteStock()) {
            lblErreur.setText("Stock insuffisant ! Stock disponible : " + produit.getQuantiteStock());
            return;
        }

        // Attribution du bon type d'enum (APPROVISIONNEMENT pour une entrée)
        TypeMouvement type = isSortie ? TypeMouvement.SORTIE : TypeMouvement.ENTREE;

        Mouvement m = new Mouvement();
        m.setProduit(produit);
        m.setType(type);
        m.setQuantite(quantite);
        m.setMotif(motif);
        m.setDateMouvement(LocalDateTime.now());

        if (UserSession.getInstance() != null) {
            m.setUtilisateur(UserSession.getInstance().getUtilisateurConnecte());
        }

        try {
            mouvementService.enregistrerMouvement(m);
            sauvegardeReussie = true;
            fermer();
        } catch (Exception e) {
            lblErreur.setText(e.getMessage());
        }
    }

    @FXML
    public void annuler() {
        fermer();
    }

    private void fermer() {
        if (cmbProduit != null && cmbProduit.getScene() != null && cmbProduit.getScene().getWindow() != null) {
            ((Stage) cmbProduit.getScene().getWindow()).close();
        }
    }

    public boolean isSauvegardeReussie() {
        return sauvegardeReussie;
    }
}