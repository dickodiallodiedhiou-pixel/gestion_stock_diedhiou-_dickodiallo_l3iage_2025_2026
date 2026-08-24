package com.gestionstock.service;

import com.gestionstock.model.Fournisseur;
import java.util.List;

public interface FournisseurService {
    List<Fournisseur> findAll();
    long countProduitsRattaches(int fournisseurId);
    void enregistrer(Fournisseur fournisseur);
    void modifier(Fournisseur fournisseur);
    void supprimer(int id);
}