package com.gestionstock.service;

import com.gestionstock.model.Produit;

import java.util.List;
import java.util.Optional;

public interface ProduitService {
    List<Produit> findAllProduits();
    Optional<Produit> findById(int id);
    List<Produit> findByCategorie(int categorieId);
   // void addProduit(Produit p);
    //void updateProduit(Produit p);
    //void deleteProduit(int id);
    List<Produit> findByStockBas();
    // --- Méthodes requises pour le Dashboard ---
    long countTotalProduits();
    long countStockBas();
    Double getValeurTotaleStock();
    void enregistrer(Produit produit);
    void modifier(Produit produit);
    void save(Produit produit);
    void supprimer(int id); // ou Long selon le type dans Produit
}
