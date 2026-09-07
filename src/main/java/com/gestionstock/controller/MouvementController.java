package com.gestionstock.controller;

import com.gestionstock.model.Mouvement;
import com.gestionstock.model.enums.TypeMouvement;
import com.gestionstock.service.MouvementService;
import com.gestionstock.service.MouvementServiceImpl;
import javafx.scene.Parent;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class MouvementController {

    @FXML private ComboBox<String> cmbFiltreType;
    @FXML private DatePicker dpDebut;
    @FXML private DatePicker dpFin;

    @FXML private TableView<Mouvement> tableMouvements;
    @FXML private TableColumn<Mouvement, String> colDate;
    @FXML private TableColumn<Mouvement, String> colProduit;
    @FXML private TableColumn<Mouvement, TypeMouvement> colType;
    @FXML private TableColumn<Mouvement, Integer> colQuantite;
    @FXML private TableColumn<Mouvement, String> colMotif;
    @FXML private TableColumn<Mouvement, String> colUtilisateur;

    private final MouvementService mouvementService = new MouvementServiceImpl();

    @FXML
    public void initialize() {
        cmbFiltreType.setItems(FXCollections.observableArrayList("TOUS", "ENTREE", "SORTIE"));
        cmbFiltreType.setValue("TOUS");

        configurerColonnes();
        filtrerMouvements();
    }

    private void configurerColonnes() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        colDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateMouvement() != null ? d.getValue().getDateMouvement().format(formatter) : ""
        ));
        colProduit.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getProduit() != null ? d.getValue().getProduit().getNom() : "Inconnu"
        ));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colUtilisateur.setCellValueFactory(d -> {
            var u = d.getValue().getUtilisateur();
            if (u == null) {
                return new SimpleStringProperty("N/A");
            }
            return new SimpleStringProperty(u.getNom() != null ? u.getNom() : "Utilisateur #" + u.getId());
        });
    }

    @FXML
    private void filtrerMouvements() {
        String typeSel = cmbFiltreType.getValue();
        TypeMouvement typeFilter = null;
        if ("ENTREE".equals(typeSel)) typeFilter = TypeMouvement.valueOf("ENTREE");
        else if ("SORTIE".equals(typeSel)) typeFilter = TypeMouvement.valueOf("SORTIE");

        LocalDate debutDate = dpDebut.getValue();
        LocalDate finDate = dpFin.getValue();

        LocalDateTime debut = debutDate != null ? debutDate.atStartOfDay() : null;
        LocalDateTime fin = finDate != null ? finDate.atTime(LocalTime.MAX) : null;

        tableMouvements.setItems(FXCollections.observableArrayList(
                mouvementService.findWithFilters(typeFilter, debut, fin)
        ));
    }

    @FXML
    private void reinitialiserFiltres() {
        cmbFiltreType.setValue("TOUS");
        dpDebut.setValue(null);
        dpFin.setValue(null);
        filtrerMouvements();
    }

    @FXML
    private void ouvrirDialogNouveau() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionstock/AddMouvementDialog.fxml"));
            Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Nouveau Mouvement");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));

            AddMouvementDialogController controller = loader.getController();

            dialogStage.showAndWait();

            if (controller != null && controller.isSauvegardeReussie()) {
                filtrerMouvements(); // on rafraîchit le tableau après enregistrement
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}