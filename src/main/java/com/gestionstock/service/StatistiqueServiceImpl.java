package com.gestionstock.service;

import com.gestionstock.util.JPAUtil;
import jakarta.persistence.EntityManager;
import javafx.scene.chart.PieChart;

import java.time.LocalDate;
import java.util.*;

public class StatistiqueServiceImpl implements StatistiqueService {

    @Override
    public double getValeurTotaleStock() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            Double total = em.createQuery(
                    "SELECT SUM(p.prix * p.quantiteStock) FROM Produit p", Double.class
            ).getSingleResult();
            return total != null ? total : 0.0;
        }
    }

    @Override
    public String getProduitLePlusMouvemente(LocalDate debut, LocalDate fin) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            StringBuilder jpql = new StringBuilder(
                    "SELECT m.produit.nom, SUM(m.quantite) FROM Mouvement m WHERE 1=1 "
            );

            if (debut != null) jpql.append("AND m.dateMouvement >= :debut ");
            if (fin != null) jpql.append("AND m.dateMouvement <= :fin ");

            jpql.append("GROUP BY m.produit.nom ORDER BY SUM(m.quantite) DESC");

            var query = em.createQuery(jpql.toString(), Object[].class);

            if (debut != null) query.setParameter("debut", debut.atStartOfDay());
            if (fin != null) query.setParameter("fin", fin.atTime(23, 59, 59));

            List<Object[]> res = query.setMaxResults(1).getResultList();

            if (res.isEmpty() || res.get(0)[0] == null) return "N/A";
            return res.get(0)[0] + " (" + res.get(0)[1] + " unités)";
        } catch (Exception e) {
            return "N/A";
        }
    }

    @Override
    public String getCategorieForteValeur() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<Object[]> res = em.createQuery(
                            "SELECT c.nom, SUM(p.prix * p.quantiteStock) FROM Produit p JOIN p.categorie c " +
                                    "GROUP BY c.nom ORDER BY SUM(p.prix * p.quantiteStock) DESC", Object[].class)
                    .setMaxResults(1)
                    .getResultList();

            if (res.isEmpty() || res.get(0)[0] == null) {
                return "N/A";
            }
            return (String) res.get(0)[0];
        } catch (Exception e) {
            return "N/A";
        }
    }

    @Override
    public String getFournisseurPlusDeProduits() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<Object[]> res = em.createQuery(
                            "SELECT f.nom, COUNT(p) FROM Produit p JOIN p.fournisseur f " +
                                    "GROUP BY f.nom ORDER BY COUNT(p) DESC", Object[].class)
                    .setMaxResults(1)
                    .getResultList();

            if (res.isEmpty() || res.get(0)[0] == null) {
                return "N/A";
            }
            return res.get(0)[0] + " (" + res.get(0)[1] + " prod.)";
        } catch (Exception e) {
            return "N/A";
        }
    }

    @Override
    public long getNombreSortiesRuptureEvitee(LocalDate debut, LocalDate fin) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            StringBuilder jpql = new StringBuilder(
                    "SELECT COUNT(m) FROM Mouvement m " +
                            "WHERE m.typeMouvement = 'SORTIE' " +
                            "AND m.quantiteApres <= m.produit.quantiteMin "
            );

            if (debut != null) jpql.append("AND m.dateMouvement >= :debut ");
            if (fin != null) jpql.append("AND m.dateMouvement <= :fin ");

            var query = em.createQuery(jpql.toString(), Long.class);

            if (debut != null) query.setParameter("debut", debut.atStartOfDay());
            if (fin != null) query.setParameter("fin", fin.atTime(23, 59, 59));

            Long count = query.getSingleResult();
            return count != null ? count : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public Map<String, double[]> getMouvementsMensuels(LocalDate debut, LocalDate fin) {
        Map<String, double[]> result = new LinkedHashMap<>();
        try (EntityManager em = JPAUtil.getEntityManager()) {
            StringBuilder jpql = new StringBuilder(
                    "SELECT FUNCTION('MONTH', m.dateMouvement), m.typeMouvement, SUM(m.quantite) " +
                            "FROM Mouvement m WHERE 1=1 "
            );

            if (debut != null) jpql.append("AND m.dateMouvement >= :debut ");
            if (fin != null) jpql.append("AND m.dateMouvement <= :fin ");

            jpql.append("GROUP BY FUNCTION('MONTH', m.dateMouvement), m.typeMouvement");

            var query = em.createQuery(jpql.toString(), Object[].class);

            if (debut != null) query.setParameter("debut", debut.atStartOfDay());
            if (fin != null) query.setParameter("fin", fin.atTime(23, 59, 59));

            List<Object[]> list = query.getResultList();

            for (Object[] row : list) {
                String mois = "Mois " + row[0];
                String type = row[1].toString();
                double quantite = ((Number) row[2]).doubleValue();

                result.putIfAbsent(mois, new double[]{0.0, 0.0});
                if ("ENTREE".equalsIgnoreCase(type)) {
                    result.get(mois)[0] += quantite;
                } else if ("SORTIE".equalsIgnoreCase(type)) {
                    result.get(mois)[1] += quantite;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    @Override
    public List<PieChart.Data> getRepartitionValeurStockParCategorie() {
        List<PieChart.Data> chartData = new ArrayList<>();
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<Object[]> list = em.createQuery(
                            "SELECT c.nom, SUM(p.prix * p.quantiteStock) FROM Produit p JOIN p.categorie c " +
                                    "GROUP BY c.nom", Object[].class)
                    .getResultList();

            for (Object[] row : list) {
                String catNom = (String) row[0];
                double valeur = ((Number) row[1]).doubleValue();
                chartData.add(new PieChart.Data(catNom, valeur));
            }
        }
        return chartData;
    }
}