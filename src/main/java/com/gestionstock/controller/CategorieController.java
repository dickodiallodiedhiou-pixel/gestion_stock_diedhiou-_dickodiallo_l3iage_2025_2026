package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.service.CategorieService;
import com.gestionstock.service.CategorieServiceImpl;
import javafx.beans.property.SimpleLongProperty;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import com.gestionstock.model.Utilisateur;
import com.gestionstock.model.enums.RoleUtilisateur;
import com.gestionstock.util.UserSession;
public class CategorieController {

    @FXML private Label lblTitreForm;
    @FXML private TextField txtNom;
    @FXML private TextArea txtDescription;
    @FXML private Label lblMessage;

    @FXML private TableView<Categorie> tableCategories;
    @FXML private TableColumn<Categorie, String> colNom;
    @FXML private TableColumn<Categorie, String> colDescription;
    @FXML private TableColumn<Categorie, Long> colNbProduits;
    @FXML private TableColumn<Categorie, Void> colActions;

    private final CategorieService categorieService = new CategorieServiceImpl();
    private Categorie categorieEnEdition = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerDonnees();
    }

    private void configurerColonnes() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        colNbProduits.setCellValueFactory(d ->
                new SimpleLongProperty(categorieService.countProduitsRattaches(d.getValue().getId())).asObject()
        );

        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnEdit = new Button("Edit");
            private final Button btnSuppr = new Button("Suppr");
            private final HBox container = new HBox(5, btnEdit, btnSuppr);

            {
                btnEdit.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px; -fx-cursor: hand;");
                btnSuppr.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px; -fx-cursor: hand;");

                btnEdit.setOnAction(e -> editerCategorie(getTableView().getItems().get(getIndex())));
                btnSuppr.setOnAction(e -> supprimerCategorie(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    // Seul ADMIN peut voir et cliquer sur Supprimer
                    boolean isAdmin = UserSession.getInstance().getUtilisateurConnecte() != null
                            && UserSession.getInstance().getUtilisateurConnecte().getRole() == RoleUtilisateur.ADMIN;
                    btnSuppr.setVisible(isAdmin);
                    btnSuppr.setManaged(isAdmin);
                    setGraphic(container);
                }
            }
        });
    }

    private void chargerDonnees() {
        tableCategories.setItems(FXCollections.observableArrayList(categorieService.findAll()));
    }

    @FXML
    private void enregistrerCategorie() {
        lblMessage.setText("");
        String nom = txtNom.getText().trim();

        if (nom.isEmpty()) {
            lblMessage.setText("Le nom de la catégorie est obligatoire.");
            return;
        }

        if (categorieEnEdition == null) {
            Categorie nouvelle = new Categorie();
            nouvelle.setNom(nom);
            nouvelle.setDescription(txtDescription.getText().trim());
            categorieService.enregistrer(nouvelle);
        } else {
            categorieEnEdition.setNom(nom);
            categorieEnEdition.setDescription(txtDescription.getText().trim());
            categorieService.modifier(categorieEnEdition);
        }

        reinitialiserFormulaire();
        chargerDonnees();
    }

    private void editerCategorie(Categorie c) {
        this.categorieEnEdition = c;
        lblTitreForm.setText("Modifier la Catégorie");
        txtNom.setText(c.getNom());
        txtDescription.setText(c.getDescription());
    }

    private void supprimerCategorie(Categorie c) {
        long nbProduits = categorieService.countProduitsRattaches(c.getId());
        if (UserSession.getInstance().getUtilisateurConnecte().getRole() != RoleUtilisateur.ADMIN) {
            throw new SecurityException("Opération interdite : seul un administrateur peut supprimer un produit.");
        }
        // Contrôle de sécurité avant suppression
        if (nbProduits > 0) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Suppression Impossible");
            alert.setHeaderText("Des produits sont liés à cette catégorie !");
            alert.setContentText("Impossible de supprimer la catégorie \"" + c.getNom() +
                    "\" car " + nbProduits + " produit(s) y sont encore rattaché(s). Veuillez d'abord les réassigner ou les supprimer.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment supprimer la catégorie \"" + c.getNom() + "\" ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                categorieService.supprimer(c.getId());
                chargerDonnees();
            }
        });
    }

    @FXML
    private void reinitialiserFormulaire() {
        this.categorieEnEdition = null;
        lblTitreForm.setText("Nouvelle Catégorie");
        txtNom.clear();
        txtDescription.clear();
        lblMessage.setText("");
    }
}