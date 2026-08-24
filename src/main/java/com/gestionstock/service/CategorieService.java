package com.gestionstock.service;
import com.gestionstock.model.Categorie;
import java.util.List;

public interface CategorieService {
    List<Categorie> findAll();
    long countProduitsRattaches(int categorieId);
    void enregistrer(Categorie categorie);
    void modifier(Categorie categorie);
    void supprimer(int id);
}