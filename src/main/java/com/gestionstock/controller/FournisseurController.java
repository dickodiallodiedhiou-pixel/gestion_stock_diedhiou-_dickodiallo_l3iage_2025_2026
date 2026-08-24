package com.gestionstock.controller;

import com.gestionstock.model.Fournisseur;
import com.gestionstock.service.FournisseurService;
import com.gestionstock.service.FournisseurServiceImpl;
import javafx.beans.property.SimpleLongProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

public class FournisseurController {

    @FXML private Label lblTitreForm;
    @FXML private TextField txtNom;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelephone;
    @FXML private Label lblMessage;

    @FXML private TableView<Fournisseur> tableFournisseurs;
    @FXML private TableColumn<Fournisseur, String> colNom;
    @FXML private TableColumn<Fournisseur, String> colEmail;
    @FXML private TableColumn<Fournisseur, String> colTelephone;
    @FXML private TableColumn<Fournisseur, Long> colNbProduits;
    @FXML private TableColumn<Fournisseur, Void> colActions;

    private final FournisseurService fournisseurService = new FournisseurServiceImpl();
    private Fournisseur fournisseurEnEdition = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerDonnees();
    }

    private void configurerColonnes() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("tel")); // au lieu de "telephone"

        // Nb. produits fournis calculé dynamiquement via JPA
        colNbProduits.setCellValueFactory(d ->
                new SimpleLongProperty(fournisseurService.countProduitsRattaches(d.getValue().getId())).asObject()
        );

        // Action Éditer et Supprimer par ligne
        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnEdit = new Button("Edit");
            private final Button btnSuppr = new Button("Suppr");
            private final HBox container = new HBox(5, btnEdit, btnSuppr);

            {
                btnEdit.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px; -fx-cursor: hand;");
                btnSuppr.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px; -fx-cursor: hand;");

                btnEdit.setOnAction(e -> editerFournisseur(getTableView().getItems().get(getIndex())));
                btnSuppr.setOnAction(e -> supprimerFournisseur(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    private void chargerDonnees() {
        tableFournisseurs.setItems(FXCollections.observableArrayList(fournisseurService.findAll()));
    }

    @FXML
    private void enregistrerFournisseur() {
        lblMessage.setText("");
        String nom = txtNom.getText().trim();

        if (nom.isEmpty()) {
            lblMessage.setText("Le nom du fournisseur est obligatoire.");
            return;
        }

        if (fournisseurEnEdition == null) {
            Fournisseur nouveau = new Fournisseur();
            nouveau.setNom(nom);
            nouveau.setEmail(txtEmail.getText().trim());
            nouveau.setTel(txtTelephone.getText().trim()); // <-- remplacer setTelephone par setTel
            fournisseurService.enregistrer(nouveau);
        } else {
            fournisseurEnEdition.setNom(nom);
            fournisseurEnEdition.setEmail(txtEmail.getText().trim());
            fournisseurEnEdition.setTel(txtTelephone.getText().trim()); // <-- remplacer setTelephone par setTel
            fournisseurService.modifier(fournisseurEnEdition);
        }

        reinitialiserFormulaire();
        chargerDonnees();
    }

    private void editerFournisseur(Fournisseur f) {
        this.fournisseurEnEdition = f;
        lblTitreForm.setText("Modifier le Fournisseur");
        txtNom.setText(f.getNom());
        txtEmail.setText(f.getEmail());
        txtTelephone.setText(f.getTel()); // <-- remplacer getTelephone par getTel
    }

    private void supprimerFournisseur(Fournisseur f) {
        long nbProduits = fournisseurService.countProduitsRattaches(f.getId());

        // Contrôle de dépendances strict avant suppression
        if (nbProduits > 0) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Suppression Impossible");
            alert.setHeaderText("Des produits sont liés à ce fournisseur !");
            alert.setContentText("Impossible de supprimer le fournisseur \"" + f.getNom() +
                    "\" car " + nbProduits + " produit(s) y sont encore rattaché(s). Veuillez réassigner ces produits avant toute suppression.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment supprimer le fournisseur \"" + f.getNom() + "\" ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                fournisseurService.supprimer(f.getId());
                chargerDonnees();
            }
        });
    }

    @FXML
    private void reinitialiserFormulaire() {
        this.fournisseurEnEdition = null;
        lblTitreForm.setText("Nouveau Fournisseur");
        txtNom.clear();
        txtEmail.clear();
        txtTelephone.clear();
        lblMessage.setText("");
    }
}