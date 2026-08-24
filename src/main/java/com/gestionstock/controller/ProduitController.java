package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.model.Fournisseur;
import com.gestionstock.model.Produit;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.ProduitServiceImpl;
import com.gestionstock.util.JPAUtil;
import jakarta.persistence.EntityManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class ProduitController {

    @FXML private TextField txtRecherche;
    @FXML private ComboBox<Categorie> cmbFiltreCategorie;
    @FXML private ComboBox<Fournisseur> cmbFiltreFournisseur;
    @FXML private CheckBox chkStockBas;

    @FXML private TableView<Produit> tableProduits;
    @FXML private TableColumn<Produit, String> colNom;
    @FXML private TableColumn<Produit, Double> colPrix;
    @FXML private TableColumn<Produit, String> colPrixPromo;
    @FXML private TableColumn<Produit, Integer> colStock;
    @FXML private TableColumn<Produit, Integer> colStockMin;
    @FXML private TableColumn<Produit, String> colCategorie;
    @FXML private TableColumn<Produit, String> colFournisseur;
    @FXML private TableColumn<Produit, Void> colActions;

    private final ProduitService produitService = new ProduitServiceImpl();
    private ObservableList<Produit> listeProduits = FXCollections.observableArrayList();
    private FilteredList<Produit> listeFiltree;

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerFiltresComboBox();
        chargerDonnees();
        configurerFiltres();
    }

    private void configurerColonnes() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        // Affichage conditionnel Prix Promo
        colPrixPromo.setCellValueFactory(d -> {
            Double promo = d.getValue().getPrixPromo();
            return new SimpleStringProperty((promo != null && promo > 0) ? String.valueOf(promo) : "-");
        });

        colStock.setCellValueFactory(new PropertyValueFactory<>("quantiteStock"));
        colStockMin.setCellValueFactory(new PropertyValueFactory<>("quantiteMin"));

        colCategorie.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCategorie() != null ? d.getValue().getCategorie().getNom() : "N/A"));
        colFournisseur.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFournisseur() != null ? d.getValue().getFournisseur().getNom() : "N/A"));

        // Colonne d'actions (Boutons Modifier / Supprimer par ligne)
        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnEdit = new Button("Edit");
            private final Button btnSuppr = new Button("Suppr");
            private final HBox container = new HBox(5, btnEdit, btnSuppr);

            {
                btnEdit.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px;");
                btnSuppr.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px;");

                btnEdit.setOnAction(e -> {
                    Produit p = getTableView().getItems().get(getIndex());
                    modifierProduit(p);
                });

                btnSuppr.setOnAction(e -> {
                    Produit p = getTableView().getItems().get(getIndex());
                    supprimerProduit(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    private void chargerFiltresComboBox() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<Categorie> cats = em.createQuery("SELECT c FROM Categorie c", Categorie.class).getResultList();
            List<Fournisseur> fours = em.createQuery("SELECT f FROM Fournisseur f", Fournisseur.class).getResultList();
            cmbFiltreCategorie.setItems(FXCollections.observableArrayList(cats));
            cmbFiltreFournisseur.setItems(FXCollections.observableArrayList(fours));
        }
    }

    private void chargerDonnees() {
        listeProduits.setAll(produitService.findAllProduits());
        listeFiltree = new FilteredList<>(listeProduits, p -> true);
        tableProduits.setItems(listeFiltree);
    }

    private void configurerFiltres() {
        Runnable appliquerFiltres = () -> listeFiltree.setPredicate(p -> {
            String nomQuery = txtRecherche.getText() != null ? txtRecherche.getText().toLowerCase().trim() : "";
            Categorie catSel = cmbFiltreCategorie.getValue();
            Fournisseur fourSel = cmbFiltreFournisseur.getValue();
            boolean basUniquement = chkStockBas.isSelected();

            boolean matchNom = nomQuery.isEmpty() || p.getNom().toLowerCase().contains(nomQuery);
            boolean matchCat = catSel == null || (p.getCategorie() != null && p.getCategorie().getId() == catSel.getId());
            boolean matchFour = fourSel == null || (p.getFournisseur() != null && p.getFournisseur().getId() == fourSel.getId());
            boolean matchStock = !basUniquement || (p.getQuantiteStock() <= p.getQuantiteMin());

            return matchNom && matchCat && matchFour && matchStock;
        });

        txtRecherche.textProperty().addListener((obs, oldV, newV) -> appliquerFiltres.run());
        cmbFiltreCategorie.valueProperty().addListener((obs, oldV, newV) -> appliquerFiltres.run());
        cmbFiltreFournisseur.valueProperty().addListener((obs, oldV, newV) -> appliquerFiltres.run());
        chkStockBas.selectedProperty().addListener((obs, oldV, newV) -> appliquerFiltres.run());
    }

    @FXML
    private void reinitialiserFiltres() {
        txtRecherche.clear();
        cmbFiltreCategorie.setValue(null);
        cmbFiltreFournisseur.setValue(null);
        chkStockBas.setSelected(false);
    }

    @FXML
    private void ajouterProduit() {
        ouvrirDialog(null);
    }

    private void modifierProduit(Produit p) {
        ouvrirDialog(p);
    }

    private void ouvrirDialog(Produit p) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionstock/AddProduitDialog.fxml"));
            Parent root = loader.load();

            AddProduitDialogController ctrl = loader.getController();
            ctrl.setProduit(p);

            Stage stage = new Stage();
            stage.setTitle(p == null ? "Nouveau Produit" : "Modifier Produit");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (ctrl.estConfirme()) {
                Produit prodForm = ctrl.getProduit();
                // Si id est de type int (la valeur par défaut est 0)
                if (prodForm.getId() == 0) {
                    produitService.enregistrer(prodForm);
                } else {
                    produitService.modifier(prodForm);
                }
                chargerDonnees();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void supprimerProduit(Produit p) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer " + p.getNom() + " ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                produitService.supprimer(p.getId());
                chargerDonnees();
            }
        });
    }
}