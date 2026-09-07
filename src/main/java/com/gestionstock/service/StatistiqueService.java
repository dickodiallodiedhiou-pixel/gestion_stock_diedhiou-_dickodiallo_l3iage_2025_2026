package com.gestionstock.service;

import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatistiqueService {
    double getValeurTotaleStock();
    String getProduitLePlusMouvemente(LocalDate debut, LocalDate fin);
    String getCategorieForteValeur();
    String getFournisseurPlusDeProduits();
    long getNombreSortiesRuptureEvitee(LocalDate debut, LocalDate fin);

    Map<String, double[]> getMouvementsMensuels(LocalDate debut, LocalDate fin);
    List<PieChart.Data> getRepartitionValeurStockParCategorie();
}