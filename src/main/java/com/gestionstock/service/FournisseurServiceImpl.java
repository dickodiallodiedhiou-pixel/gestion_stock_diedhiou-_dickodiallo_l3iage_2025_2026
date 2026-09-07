package com.gestionstock.service;

import com.gestionstock.model.Fournisseur;
import com.gestionstock.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class FournisseurServiceImpl implements FournisseurService {

    @Override
    public List<Fournisseur> findAll() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery("SELECT f FROM Fournisseur f ORDER BY f.nom", Fournisseur.class).getResultList();
        }
    }

    @Override
    public long countProduitsRattaches(int fournisseurId) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT COUNT(p) FROM Produit p WHERE p.fournisseur.id = :fourId", Long.class)
                    .setParameter("fourId", fournisseurId)
                    .getSingleResult();
        }
    }

    @Override
    public void enregistrer(Fournisseur fournisseur) {
        // Validation du nom
        if (fournisseur.getNom() == null || fournisseur.getNom().trim().length() < 2) {
            throw new IllegalArgumentException("Le nom du fournisseur doit contenir au moins 2 caractères.");
        }

        // Validation du téléphone
        String tel = fournisseur.getTel();
        if (tel != null && !tel.trim().isEmpty()) {
            if (!tel.trim().matches("^(77|78|75|76|70)[0-9]{7}$")) {
                throw new IllegalArgumentException("Le téléphone doit comporter 9 chiffres et débuter par 77, 78, 75, 76 ou 70.");
            }
        }

        //Validation de l'email
        String email = fournisseur.getEmail();
        if (email != null && !email.trim().isEmpty()) {
            if (!email.trim().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new IllegalArgumentException("L'adresse email du fournisseur est invalide.");
            }
        }

        // Persistance JPA
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(fournisseur);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void modifier(Fournisseur fournisseur) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(fournisseur);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void supprimer(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Fournisseur f = em.find(Fournisseur.class, id);
            if (f != null) em.remove(f);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}