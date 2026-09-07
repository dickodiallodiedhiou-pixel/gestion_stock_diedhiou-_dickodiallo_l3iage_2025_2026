package com.gestionstock.controller;

import com.gestionstock.service.StatistiqueService;
import com.gestionstock.service.StatistiqueServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import java.time.LocalDate;
import java.util.Map;

public class StatistiquesController {

    @FXML private DatePicker dpDebut;
    @FXML private DatePicker dpFin;

    @FXML private Label lblValeurTotaleStock;
    @FXML private Label lblProduitPlusMouvemente;
    @FXML private Label lblTopCategorie;
    @FXML private Label lblTopFournisseur;
    @FXML private Label lblRupturesEvitees;

    @FXML private BarChart<String, Number> chartMouvementsMensuels;
    @FXML private PieChart chartValeurParCategorie;

    private final StatistiqueService statistiqueService = new StatistiqueServiceImpl();

    @FXML
    public void initialize() {
        chargerStatistiques(null, null);
    }

    @FXML
    private void filtrerStatistiques() {
        LocalDate debut = dpDebut.getValue();
        LocalDate fin = dpFin.getValue();
        chargerStatistiques(debut, fin);
    }

    @FXML
    private void reinitialiserFiltres() {
        dpDebut.setValue(null);
        dpFin.setValue(null);
        chargerStatistiques(null, null);
    }

    private void chargerStatistiques(LocalDate debut, LocalDate fin) {
        // Chargement des cartes / KPIs
        lblValeurTotaleStock.setText(String.format("%.2f FCFA", statistiqueService.getValeurTotaleStock()));
        lblProduitPlusMouvemente.setText(statistiqueService.getProduitLePlusMouvemente(debut, fin));
        lblTopCategorie.setText(statistiqueService.getCategorieForteValeur());
        lblTopFournisseur.setText(statistiqueService.getFournisseurPlusDeProduits());
        lblRupturesEvitees.setText(String.valueOf(statistiqueService.getNombreSortiesRuptureEvitee(debut, fin)));

        // Chargement du BarChart (Entrées vs Sorties)
        chartMouvementsMensuels.getData().clear();
        XYChart.Series<String, Number> seriesEntrees = new XYChart.Series<>();
        seriesEntrees.setName("Entrées");

        XYChart.Series<String, Number> seriesSorties = new XYChart.Series<>();
        seriesSorties.setName("Sorties");

        Map<String, double[]> dataMouvements = statistiqueService.getMouvementsMensuels(debut, fin);
        dataMouvements.forEach((mois, vals) -> {
            seriesEntrees.getData().add(new XYChart.Data<>(mois, vals[0]));
            seriesSorties.getData().add(new XYChart.Data<>(mois, vals[1]));
        });

        chartMouvementsMensuels.getData().addAll(seriesEntrees, seriesSorties);

        // Chargement du PieChart (Répartition valeur par catégorie)
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                statistiqueService.getRepartitionValeurStockParCategorie()
        );
        chartValeurParCategorie.setData(pieChartData);
    }
}