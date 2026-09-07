package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.model.Fournisseur;
import com.gestionstock.model.Produit;
import com.gestionstock.service.CategorieService;
import com.gestionstock.service.CategorieServiceImpl;
import com.gestionstock.service.FournisseurService;
import com.gestionstock.service.FournisseurServiceImpl;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.ProduitServiceImpl;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class AddProduitDialogController {

    @FXML private TextField txtNom;
    @FXML private ComboBox<Categorie> cmbCategorie;
    @FXML private ComboBox<Fournisseur> cmbFournisseur;
    @FXML private TextField txtPrix;
    @FXML private TextField txtPrixPromo;
    @FXML private TextField txtQuantiteStock;
    @FXML private TextField txtQuantiteMin;
    @FXML private Label lblErreur;

    private final ProduitService produitService = new ProduitServiceImpl();
    private final CategorieService categorieService = new CategorieServiceImpl();
    private final FournisseurService fournisseurService = new FournisseurServiceImpl();

    private Produit produit;

    @FXML
    public void initialize() {
        // Chargement des ComboBox
        cmbCategorie.setItems(FXCollections.observableArrayList(categorieService.findAll()));
        cmbFournisseur.setItems(FXCollections.observableArrayList(fournisseurService.findAll()));

        cmbCategorie.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Categorie item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });
        cmbCategorie.setButtonCell(cmbCategorie.getCellFactory().call(null));

        cmbFournisseur.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Fournisseur item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });
        cmbFournisseur.setButtonCell(cmbFournisseur.getCellFactory().call(null));

        // Application des filtres de saisie numérique dans les champs textuels
        appliquerValidationNumerique(txtPrix, true);
        appliquerValidationNumerique(txtPrixPromo, true);
        appliquerValidationNumerique(txtQuantiteStock, false);
        appliquerValidationNumerique(txtQuantiteMin, false);
    }

    public void setProduit(Produit p) {
        this.produit = p;
        if (p != null) {
            txtNom.setText(p.getNom());
            cmbCategorie.setValue(p.getCategorie());
            cmbFournisseur.setValue(p.getFournisseur());
            txtPrix.setText(String.valueOf(p.getPrix()));
            txtPrixPromo.setText(p.getPrixPromo() != null ? String.valueOf(p.getPrixPromo()) : "");
            txtQuantiteStock.setText(String.valueOf(p.getQuantiteStock()));
            txtQuantiteMin.setText(String.valueOf(p.getQuantiteMin()));
        }
    }

    private void appliquerValidationNumerique(TextField textField, boolean autoriserDecimal) {
        if (textField == null) return;
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;
            String regex = autoriserDecimal ? "\\d*(\\.\\d*)?" : "\\d*";
            if (!newValue.matches(regex)) {
                textField.setText(oldValue);
            }
        });
    }

    public boolean enregistrer() {
        if (lblErreur != null) lblErreur.setText("");

        String nom = txtNom.getText().trim();
        Categorie categorie = cmbCategorie.getValue();
        Fournisseur fournisseur = cmbFournisseur.getValue();

        // Valider la présence des champs requis et sélection BDD
        if (nom.isEmpty() || categorie == null || fournisseur == null ||
                txtPrix.getText().trim().isEmpty() ||
                txtQuantiteStock.getText().trim().isEmpty() ||
                txtQuantiteMin.getText().trim().isEmpty()) {
            afficherErreur("Veuillez remplir tous les champs obligatoires.");
            return false;
        }

        // Valider du nom
        if (nom.length() < 2) {
            afficherErreur("Le nom du produit doit contenir au moins 2 caractères.");
            return false;
        }

        try {
            double prix = Double.parseDouble(txtPrix.getText().trim());
            int quantiteStock = Integer.parseInt(txtQuantiteStock.getText().trim());
            int quantiteMin = Integer.parseInt(txtQuantiteMin.getText().trim());

            // Valider du prix
            if (prix <= 0) {
                afficherErreur("Le prix doit être strictement supérieur à 0.");
                return false;
            }

            // Valider des quantités
            if (quantiteStock < 0 || quantiteMin < 0) {
                afficherErreur("Les quantités doivent être supérieures ou égales à 0.");
                return false;
            }

            // Valider du prix promo
            Double prixPromo = null;
            String strPrixPromo = txtPrixPromo.getText().trim();
            if (!strPrixPromo.isEmpty()) {
                prixPromo = Double.parseDouble(strPrixPromo);
                if (prixPromo <= 0) {
                    afficherErreur("Le prix promo doit être strictement supérieur à 0.");
                    return false;
                }
                if (prixPromo >= prix) {
                    afficherErreur("Le prix promo doit être strictement inférieur au prix normal.");
                    return false;
                }
            }

            if (produit == null) {
                produit = new Produit();
            }

            produit.setNom(nom);
            produit.setCategorie(categorie);
            produit.setFournisseur(fournisseur);
            produit.setPrix(prix);
            produit.setPrixPromo(prixPromo);
            produit.setQuantiteStock(quantiteStock);
            produit.setQuantiteMin(quantiteMin);

            produitService.save(produit);
            return true;

        } catch (NumberFormatException e) {
            afficherErreur("Veuillez saisir des valeurs numériques valides.");
            return false;
        } catch (Exception e) {
            afficherErreur(e.getMessage());
            return false;
        }
    }

    private void afficherErreur(String message) {
        if (lblErreur != null) {
            lblErreur.setText(message);
        }
    }
}