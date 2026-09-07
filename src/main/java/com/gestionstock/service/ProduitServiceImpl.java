package com.gestionstock.service;

import com.gestionstock.model.Produit;
import com.gestionstock.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class ProduitServiceImpl implements ProduitService {

    @Override
    public List<Produit> findAllProduits() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT p FROM Produit p " +
                            "LEFT JOIN FETCH p.categorie " +
                            "LEFT JOIN FETCH p.fournisseur " +
                            "ORDER BY p.nom",
                    Produit.class
            ).getResultList();
        }
    }

    @Override
    public Optional<Produit> findById(int id) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return Optional.ofNullable(em.find(Produit.class, id));
        }
    }

    @Override
    public List<Produit> findByCategorie(int categorieId) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT p FROM Produit p " +
                            "WHERE p.categorie.id = :catId " +
                            "ORDER BY p.nom",
                    Produit.class
            ).setParameter("catId", categorieId).getResultList();
        }
    }

    @Override
    public void enregistrer(Produit produit) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(produit);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la sauvegarde du produit", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void modifier(Produit produit) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(produit);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la modification du produit", e);
        } finally {
            em.close();
        }
    }
    @Override
    public void save(Produit produit) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (produit.getId() == 0) {
                em.persist(produit);
            } else {
                em.merge(produit);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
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
            Produit produit = em.find(Produit.class, id);
            if (produit != null) {
                em.remove(produit);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la suppression du produit", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Produit> findByStockBas() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT p FROM Produit p " +
                            "WHERE p.quantiteStock <= p.quantiteMin " +
                            "ORDER BY p.quantiteStock",
                    Produit.class
            ).getResultList();
        }
    }

    @Override
    public Double getValeurTotaleStock() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            Double total = em.createQuery(
                    "SELECT SUM(p.quantiteStock * p.prix) FROM Produit p", Double.class
            ).getSingleResult();
            return total != null ? total : 0.0;
        }
    }

    @Override
    public long countTotalProduits() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery("SELECT COUNT(p) FROM Produit p", Long.class).getSingleResult();
        }
    }

    @Override
    public long countStockBas() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT COUNT(p) FROM Produit p WHERE p.quantiteStock <= p.quantiteMin",
                    Long.class
            ).getSingleResult();
        }
    }
}