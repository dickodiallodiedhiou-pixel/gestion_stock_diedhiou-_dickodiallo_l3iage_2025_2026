package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.model.Fournisseur;
import com.gestionstock.model.Produit;
import com.gestionstock.util.JPAUtil;
import jakarta.persistence.EntityManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.List;

public class AddProduitDialogController {

    @FXML private Label lblTitre;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrix;
    @FXML private TextField txtPrixPromo;
    @FXML private TextField txtQuantiteStock;
    @FXML private TextField txtQuantiteMin;
    @FXML private ComboBox<Categorie> cmbCategorie;
    @FXML private ComboBox<Fournisseur> cmbFournisseur;
    @FXML private Label lblErreur;

    private Produit produit;
    private boolean confirme = false;

    @FXML
    public void initialize() {
        chargerComboBoxes();
    }

    private void chargerComboBoxes() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<Categorie> cats = em.createQuery("SELECT c FROM Categorie c", Categorie.class).getResultList();
            List<Fournisseur> fours = em.createQuery("SELECT f FROM Fournisseur f", Fournisseur.class).getResultList();

            cmbCategorie.setItems(FXCollections.observableArrayList(cats));
            cmbFournisseur.setItems(FXCollections.observableArrayList(fours));
        }
    }

    public void setProduit(Produit p) {
        this.produit = p;
        if (p != null) {
            lblTitre.setText("Modifier le Produit");
            txtNom.setText(p.getNom());
            txtPrix.setText(String.valueOf(p.getPrix()));
            txtPrixPromo.setText(p.getPrixPromo() != null ? String.valueOf(p.getPrixPromo()) : "");
            txtQuantiteStock.setText(String.valueOf(p.getQuantiteStock()));
            txtQuantiteMin.setText(String.valueOf(p.getQuantiteMin()));
            cmbCategorie.setValue(p.getCategorie());
            cmbFournisseur.setValue(p.getFournisseur());
        } else {
            lblTitre.setText("Nouveau Produit");
            this.produit = new Produit();
        }
    }

    public boolean estConfirme() { return confirme; }
    public Produit getProduit() { return produit; }

    @FXML
    private void enregistrer() {
        try {
            if (txtNom.getText().trim().isEmpty()) {
                lblErreur.setText("Le nom est obligatoire.");
                return;
            }

            produit.setNom(txtNom.getText().trim());
            produit.setPrix(Double.parseDouble(txtPrix.getText().trim()));

            String promoStr = txtPrixPromo.getText().trim();
            produit.setPrixPromo(promoStr.isEmpty() ? null : Double.parseDouble(promoStr));

            produit.setQuantiteStock(Integer.parseInt(txtQuantiteStock.getText().trim()));
            produit.setQuantiteMin(Integer.parseInt(txtQuantiteMin.getText().trim()));
            produit.setCategorie(cmbCategorie.getValue());
            produit.setFournisseur(cmbFournisseur.getValue());

            confirme = true;
            fermer();
        } catch (NumberFormatException e) {
            lblErreur.setText("Format numérique invalide pour le prix ou les quantités.");
        }
    }

    @FXML
    private void annuler() {
        fermer();
    }

    private void fermer() {
        Stage stage = (Stage) txtNom.getScene().getWindow();
        stage.close();
    }
}