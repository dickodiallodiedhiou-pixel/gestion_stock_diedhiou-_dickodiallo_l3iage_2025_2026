package com.gestionstock.service;

import com.gestionstock.model.Mouvement;
import com.gestionstock.model.Produit;
import com.gestionstock.model.enums.TypeMouvement;
import com.gestionstock.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.util.List;

public class MouvementServiceImpl implements MouvementService {

    @Override
    public List<Mouvement> findWithFilters(TypeMouvement type, LocalDateTime debut, LocalDateTime fin) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            StringBuilder jpql = new StringBuilder("SELECT m FROM Mouvement m LEFT JOIN FETCH m.produit LEFT JOIN FETCH m.utilisateur WHERE 1=1 ");

            if (type != null) {
                jpql.append("AND m.type = :type ");
            }
            if (debut != null) {
                jpql.append("AND m.dateMouvement >= :debut ");
            }
            if (fin != null) {
                jpql.append("AND m.dateMouvement <= :fin ");
            }

            jpql.append("ORDER BY m.dateMouvement DESC");

            TypedQuery<Mouvement> query = em.createQuery(jpql.toString(), Mouvement.class);

            if (type != null) query.setParameter("type", type);
            if (debut != null) query.setParameter("debut", debut);
            if (fin != null) query.setParameter("fin", fin);

            return query.getResultList();
        }
    }

    @Override
    public void enregistrerMouvement(Mouvement mouvement) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Produit produit = em.find(Produit.class, mouvement.getProduit().getId());
            if (produit == null) {
                throw new IllegalArgumentException("Produit introuvable.");
            }

            // mise à jour du stock du produit selon le type
            if (mouvement.getType() == TypeMouvement.ENTREE) {
                produit.setQuantiteStock(produit.getQuantiteStock() + mouvement.getQuantite());
            } else if (mouvement.getType() == TypeMouvement.SORTIE) {
                if (produit.getQuantiteStock() < mouvement.getQuantite()) {
                    throw new IllegalArgumentException("Stock insuffisant ! Stock actuel : " + produit.getQuantiteStock());
                }
                produit.setQuantiteStock(produit.getQuantiteStock() - mouvement.getQuantite());
            }

            // persistance du mouvement et mise à jour du produit
            mouvement.setProduit(produit);
            em.merge(produit);
            em.persist(mouvement);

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
}